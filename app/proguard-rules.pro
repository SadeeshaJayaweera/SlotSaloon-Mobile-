## ProGuard and R8 optimization rules for SlotSaloon Mobile
-keepattributes Signature
-keepattributes *Annotation*

# Keep Domain Entities and Room Data Objects
-keep class com.slotsaloon.mobile.data.entity.** { *; }
-keep class com.slotsaloon.mobile.data.model.** { *; }
-keep class com.slotsaloon.mobile.security.crypto.** { *; }
-keep class com.slotsaloon.mobile.triage.model.** { *; }
-keep class com.slotsaloon.mobile.scheduling.model.** { *; }

# Keep Retrofit & Gson models
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
# Production Optimization Parameter #1
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #2
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #3
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #4
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #5
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #6
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #7
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #8
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #9
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #10
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #11
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #12
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #13
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #14
-repackageclasses 'com.slotsaloon.mobile.obf'
# Production Optimization Parameter #15
-repackageclasses 'com.slotsaloon.mobile.obf'
