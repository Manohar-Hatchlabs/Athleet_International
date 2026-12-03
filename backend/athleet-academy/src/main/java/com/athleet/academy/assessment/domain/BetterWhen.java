package com.athleet.academy.assessment.domain;

/**
 * Which way a result is better, for rankings. LOWER suits a timed dash; NOT_RANKED suits body measurements such as
 * height. For a DROPDOWN parameter the order of its options is the scale.
 */
public enum BetterWhen {
    HIGHER, LOWER, NOT_RANKED
}
