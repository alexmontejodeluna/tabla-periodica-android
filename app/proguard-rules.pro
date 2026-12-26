# Tabla Periódica Interactiva — Autor: Alejandro Montejo de Luna
# Copyright (c) 2026 Alejandro Montejo de Luna
# Preserve kotlinx.serialization metadata for offline JSON decoding
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class es.tablaperiodica.app.data.dto.**$$serializer { *; }
-keepclassmembers class es.tablaperiodica.app.data.dto.** {
    *** Companion;
}
-keepclasseswithmembers class es.tablaperiodica.app.data.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Preserve AppFunctions KSP-generated service entry point, inventory, factories, and registries
-keep @androidx.appfunctions.AppFunctionSerializable class * { *; }
-keep class es.tablaperiodica.app.platform.appfunctions.** { *; }
-keep class appfunctions_aggregated_deps.** { *; }
