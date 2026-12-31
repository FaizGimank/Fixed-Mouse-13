package androidx.annotation; public @interface RestrictTo { Scope[] value() default {}; enum Scope{LIBRARY_GROUP_PREFIX,LIBRARY_GROUP,LIBRARY} }
