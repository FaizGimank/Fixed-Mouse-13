package androidx.annotation; public @interface NonNull { Scope[] value() default {}; enum Scope{LIBRARY_GROUP_PREFIX,LIBRARY_GROUP,LIBRARY} }
