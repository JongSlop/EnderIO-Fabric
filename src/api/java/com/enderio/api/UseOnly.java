package com.enderio.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

/**
 * Marks a method or field to only be used on a logical side. Documentation only; nothing enforces it.
 */
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.CONSTRUCTOR})
public @interface UseOnly {
    LogicalSide value();
}
