# App.css - Frontend Stylesheet

## Overview

`App.css` contains all styles for the Voice Automation Hub frontend. It implements a modern, glass-morphism design with light/dark theme support and performance optimizations.

**Location:** `frontend/src/App.css`

## Design Philosophy

- **Glass Morphism:** Frosted glass effect with backdrop blur
- **Modern UI:** Clean, minimal design
- **Performance:** Optimized animations and transitions
- **Accessibility:** Reduced motion support
- **Responsive:** Mobile-first approach

## Theme System

### CSS Variables

#### Dark Theme (Default)
```css
--primary: #3b82f6
--bg-primary: #0a0e1a
--text-primary: #f8fafc
--glass-bg: rgba(15, 20, 25, 0.75)
```

#### Light Theme
```css
--primary: #2563eb
--bg-primary: #fafbfc
--text-primary: #0f172a
--glass-bg: rgba(255, 255, 255, 0.85)
```

### Theme Toggle
- Stored in localStorage
- Applied via `data-theme` attribute
- Smooth transitions (0.2s)

## Component Styles

### .app
**Purpose:** Main application container

**Properties:**
- Full viewport height
- Background gradient
- Padding: 16px
- Theme-aware colors

### .app-container
**Purpose:** Content container

**Properties:**
- Max width: 1200px
- Centered
- GPU acceleration (`will-change`)

### .app-header
**Purpose:** Application header

**Properties:**
- Glass morphism effect
- Backdrop blur: 8px
- Rounded corners: 20px
- Padding: 24px 32px

### .main-nav
**Purpose:** Navigation tabs

**Properties:**
- Flexbox layout
- Gap: 8px
- Glass morphism
- Backdrop blur: 8px

### .nav-item
**Purpose:** Navigation tab item

**States:**
- Default: Transparent background
- Hover: Background color change, scale up
- Active: Primary color background, border

**Transitions:**
- Transform: 0.1s
- Background: 0.1s

### .voice-button
**Purpose:** Main voice command button

**States:**
- Default: Primary color border, glass effect
- Hover: Scale up, enhanced shadow
- Listening: Green color, pulse effect
- Processing: Yellow/orange gradient
- Disabled: Reduced opacity

**Properties:**
- Large padding: 36px 56px
- Rounded: 20px
- Font size: 18px
- GPU acceleration

### .device-card
**Purpose:** Device information card

**Properties:**
- Glass morphism
- Backdrop blur: 8px
- Rounded: 18px
- Padding: 24px
- Grid layout support

**States:**
- Default: Standard styling
- Hover: Lift effect, border highlight
- Active: Green border, background tint

**Performance:**
- `will-change: transform`
- Fast transitions (0.15s)

### .device-toggle
**Purpose:** Device on/off toggle button

**Properties:**
- No background
- Cursor pointer
- Scale on hover/active

### .transcription-box
**Purpose:** Live transcription display

**Properties:**
- Glass morphism
- Backdrop blur: 8px
- Rounded: 16px
- Padding: 24px

**Content:**
- Final transcript (blue highlight)
- Interim transcript (gray, with cursor)
- Placeholder text

### .command-input
**Purpose:** Text command input field

**Properties:**
- Glass morphism
- Backdrop blur: 8px
- Rounded: 14px
- Padding: 16px 20px

**States:**
- Default: Standard border
- Focus: Primary color border, shadow, lift effect
- Disabled: Reduced opacity

### .execute-button
**Purpose:** Execute command button

**Properties:**
- Gradient background
- Rounded: 14px
- Padding: 16px 40px
- Uppercase text

**States:**
- Default: Primary gradient
- Hover: Enhanced shadow, lift
- Active: Pressed effect
- Disabled: Reduced opacity

## Performance Optimizations

### Transitions
- Reduced from 0.2s+ to 0.1s
- Only essential properties
- GPU-accelerated transforms

### Animations
- Removed expensive animations
- Simplified keyframes
- Reduced animation durations

### Backdrop Filter
- Reduced blur from 12px to 8px
- Removed unnecessary blur effects
- Optimized for performance

### Will-Change
Applied to:
- `.app-container`
- `.voice-button`
- `.nav-item.active`
- `.device-card`
- `.command-input`
- `.execute-button`

## Responsive Design

### Breakpoints

#### Mobile (< 768px)
- Single column layout
- Reduced padding
- Smaller font sizes
- Stacked navigation

#### Tablet (768px - 1024px)
- Two column layout
- Medium padding
- Adjusted font sizes

#### Desktop (> 1024px)
- Multi-column layout
- Full padding
- Large font sizes

## Accessibility

### Reduced Motion
```css
@media (prefers-reduced-motion: reduce) {
  * {
    animation-duration: 0.01ms !important;
    transition-duration: 0.01ms !important;
  }
}
```

### Focus States
- Visible focus outlines
- Keyboard navigation support
- ARIA label support

## Color System

### Primary Colors
- Blue: `#3b82f6` (dark) / `#2563eb` (light)
- Success: `#10b981`
- Error: `#ef4444`
- Warning: `#f59e0b`

### Backgrounds
- Primary: Dark theme `#0a0e1a` / Light theme `#fafbfc`
- Glass: Semi-transparent with blur
- Cards: Glass morphism effect

### Text Colors
- Primary: High contrast
- Secondary: Medium contrast
- Muted: Low contrast

## Grid Layouts

### Devices Grid
```css
grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
gap: 20px;
```

### Responsive
- Mobile: 1 column
- Tablet: 2 columns
- Desktop: 3+ columns

## Shadows

### Levels
- Small: `0 2px 8px`
- Medium: `0 4px 16px`
- Large: `0 8px 32px`

### Colors
- Dark theme: Black with high opacity
- Light theme: Black with low opacity

## Borders

### Style
- 1-2px solid
- Rounded corners
- Theme-aware colors
- Glass effect borders

## Typography

### Font Family
```css
font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', ...
```

### Sizes
- Headers: 28px, 24px, 20px
- Body: 16px, 14px
- Small: 12px

### Weights
- Bold: 700, 800
- Medium: 600
- Regular: 400

## Notes

- All transitions optimized for 60fps
- GPU acceleration where beneficial
- Minimal animations for performance
- Accessible color contrasts
- Mobile-first responsive design
