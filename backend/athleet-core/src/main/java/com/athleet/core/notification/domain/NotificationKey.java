package com.athleet.core.notification.domain;

/** The 13 per-organization notification toggles from Acadware Settings → Notifications (§10). */
public enum NotificationKey {
    BIRTHDAY_WISHES("Birthday wishes", "Send birthday wishes to students on their date of birth",
            false, true, false, "Happy Birthday, {studentName}! Wishing you a wonderful year ahead from {academyName}."),
    PAYMENT_REMINDER("Payment reminder", "Remind parents when a payment is outstanding 5 days after due date",
            false, true, true, "Reminder: A fee payment for {studentName} at {academyName} is overdue. Please settle at your earliest convenience."),
    PAYMENT_RECEIVED("Payment received", "Confirm when a fee payment is received",
            false, true, true, "Thank you! We have received your payment for {studentName} at {academyName}."),
    DOWNLOAD_INVITES("Download invites", "Send app download invite email on new registration",
            true, true, false, "Welcome to {academyName}! Download the Athleet Parent App to track schedules, attendance, and updates."),
    POST_NOTIFICATION("Post notification", "Notify audience when a new post/announcement is published",
            true, true, false, "New announcement from {academyName}: {postTitle}"),
    CHEQUE_STATUS("Cheque status", "Notify when a cheque payment status changes",
            false, true, true, "Cheque status update for {studentName} at {academyName}: {status}."),
    ATTENDANCE_CAPTURED("Attendance", "Notify parents as soon as attendance is captured/approved",
            false, true, true, "Attendance update: {studentName} was marked {attendanceStatus} for {batchName} on {date}."),
    CALENDAR_TASKS("Calendar tasks", "Notify staff/students about upcoming calendar tasks",
            false, true, false, "Reminder: You have an upcoming task \"{taskTitle}\" scheduled for {date}."),
    DEREGISTRATION("Deregistration", "Notify when a student is deregistered",
            false, true, false, "{studentName} has been deregistered from {academyName}."),
    BATCH_CAPACITY_EXCEEDED("Batch capacity exceeded", "Alert academy email when a batch reaches or exceeds capacity",
            true, true, false, "Alert: Batch {batchName} in {centerName} has reached its configured capacity."),
    PAYMENT_DUE_DATE_EXTENSION("Payment due date extension", "Notify when a payment due date is extended",
            false, true, false, "The payment due date for {studentName} at {academyName} has been extended to {dueDate}."),
    STAFF_RATING("Staff rating", "Notify when a staff rating is submitted",
            false, true, false, "A new staff rating has been recorded at {academyName}."),
    SELF_REGISTRATION("Self-registration", "Notify academy/parent on student self-registration",
            true, true, false, "A new self-registration for {studentName} has been submitted to {academyName}.");

    private final String label;
    private final String description;
    private final boolean defaultEnabled;
    private final boolean defaultEmailEnabled;
    private final boolean defaultSmsEnabled;
    private final String defaultMessageText;

    NotificationKey(String label, String description, boolean defaultEnabled,
                    boolean defaultEmailEnabled, boolean defaultSmsEnabled, String defaultMessageText) {
        this.label = label;
        this.description = description;
        this.defaultEnabled = defaultEnabled;
        this.defaultEmailEnabled = defaultEmailEnabled;
        this.defaultSmsEnabled = defaultSmsEnabled;
        this.defaultMessageText = defaultMessageText;
    }

    public String label() { return label; }
    public String description() { return description; }
    public boolean defaultEnabled() { return defaultEnabled; }
    public boolean defaultEmailEnabled() { return defaultEmailEnabled; }
    public boolean defaultSmsEnabled() { return defaultSmsEnabled; }
    public String defaultMessageText() { return defaultMessageText; }
}
