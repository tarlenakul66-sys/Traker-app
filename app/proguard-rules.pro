# Keep line numbers for crash triage while hiding local source filenames
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve @Keep annotated Firestore models and field metadata
-keep class androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId *;
    @com.google.firebase.firestore.ServerTimestamp *;
    @com.google.firebase.firestore.PropertyName *;
}
-keepattributes Signature,RuntimeVisibleAnnotations,AnnotationDefault

# Keep all DECIDELY domain/cloud models deserialized via reflection
-keep class com.example.model.** { *; }

# Credential Manager & Google Identity Services
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Firebase AI Logic & Ktor client safety
-dontwarn io.ktor.**
-dontwarn org.slf4j.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
