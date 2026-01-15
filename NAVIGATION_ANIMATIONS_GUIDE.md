# 🎬 Navigation Animations Implementation Guide

## ✅ **Already Implemented**
- **LeagueScreen** (League List)
- **LeagueDetailScreen** (League Details with tabs)

## 🎨 **Animation Patterns Available**

### **1. Slide Animations** (Currently Used - Recommended)
```kotlin
enterTransition = {
    slideInHorizontally(
        initialOffsetX = { it },  // Slide from right
        animationSpec = tween(300)
    ) + fadeIn(animationSpec = tween(300))
}
```

**Benefits:**
- ✓ Natural iOS/Android feel
- ✓ Directional navigation clarity
- ✓ Smooth 300ms duration
- ✓ Combined with fade for polish

### **2. Scale Animations** (Alternative)
```kotlin
enterTransition = {
    scaleIn(
        initialScale = 0.9f,
        animationSpec = tween(300)
    ) + fadeIn(animationSpec = tween(300))
}
```
- Good for detail → overview transitions
- Feels like "zooming in" to content

### **3. Fade Animations** (Minimal)
```kotlin
enterTransition = {
    fadeIn(animationSpec = tween(300))
}
exitTransition = {
    fadeOut(animationSpec = tween(300))
}
```
- Subtle, clean
- Best for modal-style screens

### **4. Vertical Slide** (Bottom Sheets Style)
```kotlin
enterTransition = {
    slideInVertically(
        initialOffsetY = { it }, // Slide from bottom
        animationSpec = tween(400)
    ) + fadeIn(animationSpec = tween(400))
}
```
- Great for modals or settings
- Feels like sheet appearing

### **5. Shared Element Transitions** (Advanced)
```kotlin
// Requires additional setup with sharedElement modifier
// Best for: Image → Detail Screen
```

## 📋 **Recommended Implementation Strategy**

### **Primary Screens** (List → Detail)
Use **Slide Animations** (already implemented):
- ✓ LeagueScreen → LeagueDetailScreen
- ⏳ TeamScreen → TeamDetailScreen  
- ⏳ PlayerScreen → PlayerDetailScreen
- ⏳ MatchesScreen → MatchDetailScreen

### **Secondary Screens** (Modals/Settings)
Use **Vertical Slide or Fade**:
- SearchScreen
- SettingsScreen
- FilterScreen

### **Bottom Tabs Navigation**
Use **Fade Only** (no horizontal slide):
- Matches ↔ Leagues ↔ Favorites ↔ News ↔ More
- Prevents confusing horizontal animations in bottom nav

## 🚀 **Next Files to Update**

```
1. feature/teams/src/main/java/com/football/score/teams/navigation/TeamNavigation.kt
2. feature/player/src/main/java/com/football/score/player/navigation/PlayerNavigation.kt
3. feature/matches/src/main/java/com/football/score/matches/navigation/MatchNavigation.kt
4. feature/news/src/main/java/com/football/score/news/navigation/NewsNavigation.kt
```

## 💡 **Animation Best Practices**

### **Duration**
- ✅ **300ms** - Default, feels snappy
- ⚠️ 200ms - Too fast, jarring
- ⚠️ 500ms+ - Feels sluggish

### **Easing Curves**
```kotlin
// Default (recommended)
animationSpec = tween(300)

// Custom easing
animationSpec = tween(
    durationMillis = 300,
    easing = FastOutSlowInEasing  // Material Design
)
```

### **Combined Animations**
```kotlin
slideIn + fadeIn  // ✅ Polished, smooth
slideIn + scaleIn // ⚠️ Too much, distracting
```

## 🎯 **Implementation Template**

```kotlin
fun NavGraphBuilder.yourScreen(...) {
    composable<YourRoute>(
        // FORWARD: Entering screen
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        
        // FORWARD: Leaving screen (pushed to back stack)
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 4 },  // Subtle left shift
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        
        // BACKWARD: Returning to screen (popping back)
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 4 },  // Come from left
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        
        // BACKWARD: Exiting screen (navigating back)
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },  // Exit right
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) {
        YourScreenComposable()
    }
}
```

## 🎨 **Visual Flow**

```
Forward Navigation (A → B):
┌─────────┐          ┌─────────┐
│    A    │  ─→      │    B    │
│ (exits  │          │ (enters │
│  left)  │          │  right) │
└─────────┘          └─────────┘

Back Navigation (B → A):
┌─────────┐          ┌─────────┐
│    B    │  ←─      │    A    │
│ (exits  │          │ (enters │
│  right) │          │  left)  │
└─────────┘          └─────────┘
```

## ⚡ **Performance Tips**

1. **Avoid complex transitions** on low-end devices
2. **Keep duration at 300ms** max for responsiveness
3. **Use hardware acceleration** (enabled by default in Compose)
4. **Test on actual devices**, not just emulator

## 🔧 **Testing Animations**

```kotlin
// Enable animation scale in:
// Developer Options → Animation Scale → 1x (default)

// To slow down for debugging:
// Animation Scale → 5x or 10x
```

## 📦 **Required Dependencies**

```kotlin
// In build.gradle.kts
implementation("androidx.navigation:navigation-compose:2.7.x")
implementation("androidx.compose.animation:animation:1.5.x")
```

---

**Status**: ✅ League screens animated  
**Next**: Apply to Team, Player, and Match screens  
**Priority**: High - Significantly improves UX
