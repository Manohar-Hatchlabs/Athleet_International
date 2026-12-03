package com.athleet.academy.drill.service;

import com.athleet.academy.common.Text;
import com.athleet.academy.drill.domain.ActivityCategory;
import com.athleet.academy.drill.dto.DrillDtos.CategoryRequest;
import com.athleet.academy.drill.dto.DrillDtos.CategoryResponse;
import com.athleet.academy.drill.repository.ActivityCategoryRepository;
import com.athleet.academy.drill.repository.CoachingDrillRepository;
import com.athleet.core.audit.service.AuditService;
import com.athleet.core.common.error.BusinessRuleException;
import com.athleet.core.common.error.ConflictException;
import com.athleet.core.common.error.ForbiddenException;
import com.athleet.core.common.error.NotFoundException;
import com.athleet.core.iam.domain.AccessLevel;
import com.athleet.core.iam.domain.AppModule;
import com.athleet.core.iam.service.AccessService;
import com.athleet.core.iam.service.OrgAccess;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * The academy's activity category tree, used to file coaching drills. Any staff member may read it; changing it is a
 * head-office setting.
 */
@Service
public class ActivityCategoryService {

    private final AccessService access;
    private final ActivityCategoryRepository categories;
    private final CoachingDrillRepository drills;
    private final AuditService audit;

    public ActivityCategoryService(AccessService access, ActivityCategoryRepository categories,
                                   CoachingDrillRepository drills, AuditService audit) {
        this.access = access;
        this.categories = categories;
        this.drills = drills;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> list(UUID orgId) {
        access.resolve(orgId);
        CategoryTree tree = tree(orgId);
        Map<UUID, Long> counts = drills.countByCategory(orgId).stream()
                .collect(Collectors.toMap(row -> (UUID) row[0], row -> (Long) row[1]));
        return tree.inOrder().stream().map(c -> response(tree, c, counts.getOrDefault(c.getId(), 0L))).toList();
    }

    @Transactional
    public CategoryResponse create(UUID orgId, CategoryRequest r) {
        OrgAccess a = requireChange(orgId);
        CategoryTree tree = tree(orgId);
        if (tree.size() >= CategoryTree.MAX_CATEGORIES) {
            throw tooMany();
        }
        String name = Text.clean(r.name());
        checkPlace(tree, null, r.parentId(), name);
        ActivityCategory c = categories.save(new ActivityCategory(orgId, r.parentId(), name, r.scope(), r.active()));
        tree.add(c);
        audit.record(orgId, a.userId(), "ACTIVITY_CATEGORY", c.getId(), "CREATE", null);
        return response(tree, c, 0);
    }

    @Transactional
    public CategoryResponse update(UUID orgId, UUID categoryId, CategoryRequest r) {
        OrgAccess a = requireChange(orgId);
        CategoryTree tree = new CategoryTree(categories.lockAll(orgId));
        ActivityCategory c = load(tree, categoryId);
        String name = Text.clean(r.name());
        checkPlace(tree, categoryId, r.parentId(), name);
        c.update(r.parentId(), name, r.scope(), r.active());
        categories.flush();
        audit.record(orgId, a.userId(), "ACTIVITY_CATEGORY", categoryId, "UPDATE", "active=" + r.active());
        CategoryTree after = tree(orgId);
        long count = drills.countByCategory(orgId).stream()
                .filter(row -> categoryId.equals(row[0])).mapToLong(row -> (Long) row[1]).sum();
        return response(after, c, count);
    }

    @Transactional
    public void delete(UUID orgId, UUID categoryId) {
        OrgAccess a = requireChange(orgId);
        CategoryTree tree = tree(orgId);
        ActivityCategory c = load(tree, categoryId);
        if (tree.hasChildren(categoryId)) {
            throw new BusinessRuleException("IN_USE", "Remove or move its sub-categories first.");
        }
        if (drills.existsByCategoryId(categoryId)) {
            throw new BusinessRuleException("IN_USE", "Drills use this category. Make it inactive instead.");
        }
        categories.delete(c);
        audit.record(orgId, a.userId(), "ACTIVITY_CATEGORY", categoryId, "DELETE", null);
    }

    /** The parent must exist, must not sit under the category being moved, and the name must be free next to it. */
    private static void checkPlace(CategoryTree tree, UUID categoryId, UUID parentId, String name) {
        int above = 0;
        if (parentId != null) {
            ActivityCategory parent = tree.find(parentId)
                    .orElseThrow(() -> new NotFoundException("Parent category not found."));
            if (categoryId != null && tree.withDescendants(categoryId).contains(parentId)) {
                throw new BusinessRuleException("INVALID_PARENT", "A category cannot be moved under itself.");
            }
            above = tree.level(parent);
        }
        int below = categoryId == null ? 1 : tree.height(categoryId);
        if (above + below > CategoryTree.MAX_LEVELS) {
            throw new BusinessRuleException("TOO_DEEP",
                    "Categories can be at most " + CategoryTree.MAX_LEVELS + " levels deep.");
        }
        if (tree.child(parentId, name).filter(other -> !other.getId().equals(categoryId)).isPresent()) {
            throw new ConflictException("There is already a category with this name here.");
        }
    }

    static BusinessRuleException tooMany() {
        return new BusinessRuleException("TOO_MANY_CATEGORIES",
                "An academy can have at most " + CategoryTree.MAX_CATEGORIES + " categories.");
    }

    private CategoryTree tree(UUID orgId) {
        return new CategoryTree(categories.findByOrganizationIdOrderByNameAsc(orgId));
    }

    private static ActivityCategory load(CategoryTree tree, UUID categoryId) {
        return tree.find(categoryId).orElseThrow(() -> new NotFoundException("Category not found."));
    }

    private OrgAccess requireChange(UUID orgId) {
        OrgAccess a = access.require(orgId, AppModule.SETTINGS, AccessLevel.MANAGE);
        if (!a.allCenters()) {
            throw new ForbiddenException("Only head office can change activity categories.");
        }
        return a;
    }

    private static CategoryResponse response(CategoryTree tree, ActivityCategory c, long drillCount) {
        return new CategoryResponse(c.getId(), c.getParentId(), c.getName(), tree.path(c.getId()), tree.level(c),
                c.getScope(), c.isActive(), drillCount);
    }
}
