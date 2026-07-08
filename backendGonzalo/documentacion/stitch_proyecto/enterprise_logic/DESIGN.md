---
name: Enterprise Logic
colors:
  surface: '#fcf9f8'
  surface-dim: '#dcd9d9'
  surface-bright: '#fcf9f8'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f6f3f2'
  surface-container: '#f0eded'
  surface-container-high: '#eae7e7'
  surface-container-highest: '#e5e2e1'
  on-surface: '#1b1b1c'
  on-surface-variant: '#464554'
  inverse-surface: '#303030'
  inverse-on-surface: '#f3f0ef'
  outline: '#767586'
  outline-variant: '#c7c4d7'
  surface-tint: '#494bd6'
  primary: '#4648d4'
  on-primary: '#ffffff'
  primary-container: '#6063ee'
  on-primary-container: '#fffbff'
  inverse-primary: '#c0c1ff'
  secondary: '#006e2d'
  on-secondary: '#ffffff'
  secondary-container: '#7cf994'
  on-secondary-container: '#007230'
  tertiary: '#8d4b00'
  on-tertiary: '#ffffff'
  tertiary-container: '#b15f00'
  on-tertiary-container: '#fffbff'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#e1e0ff'
  primary-fixed-dim: '#c0c1ff'
  on-primary-fixed: '#07006c'
  on-primary-fixed-variant: '#2f2ebe'
  secondary-fixed: '#7ffc97'
  secondary-fixed-dim: '#62df7d'
  on-secondary-fixed: '#002109'
  on-secondary-fixed-variant: '#005320'
  tertiary-fixed: '#ffdcc3'
  tertiary-fixed-dim: '#ffb77d'
  on-tertiary-fixed: '#2f1500'
  on-tertiary-fixed-variant: '#6e3900'
  background: '#fcf9f8'
  on-background: '#1b1b1c'
  surface-variant: '#e5e2e1'
typography:
  headline-xl:
    fontFamily: Syne
    fontSize: 48px
    fontWeight: '700'
    lineHeight: '1.1'
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Syne
    fontSize: 32px
    fontWeight: '600'
    lineHeight: '1.2'
  headline-md:
    fontFamily: Syne
    fontSize: 24px
    fontWeight: '600'
    lineHeight: '1.3'
  body-lg:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '400'
    lineHeight: '1.6'
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: '1.5'
  body-sm:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: '1.4'
  label-caps:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '600'
    lineHeight: '1'
    letterSpacing: 0.05em
  kpi-value:
    fontFamily: Syne
    fontSize: 36px
    fontWeight: '700'
    lineHeight: '1'
  headline-lg-mobile:
    fontFamily: Syne
    fontSize: 28px
    fontWeight: '600'
    lineHeight: '1.2'
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  sidebar-width: 240px
  container-padding: 2rem
  gutter: 1rem
  stack-sm: 0.5rem
  stack-md: 1rem
  stack-lg: 1.5rem
---

## Brand & Style
The design system is engineered for high-performance enterprise operations. It balances a **Corporate/Modern** foundation with **Syne**'s avant-garde geometric influence to signal technological sophistication. 

The aesthetic is characterized by extreme precision, utilizing a clean, structured layout that minimizes cognitive load while providing high-density data visualization. The emotional response is one of reliability, control, and cutting-edge efficiency. It moves away from generic "SaaS-blue" tropes by utilizing a warmer, off-white neutral palette in light mode and a deep, obsidian-inspired dark mode, ensuring the interface feels premium and intentional.

## Colors
The palette is built on a foundation of "Functional Vibrancy." 

- **Primary/Accent:** A vivid Indigo (#6366f1) serves as the primary action color, providing a clear focal point against both neutral backgrounds.
- **Semantic Colors:** Success, Warning, and Danger colors are calibrated for high legibility and immediate recognition in operational dashboards.
- **Surface Strategy:** Light mode uses a warm, bone-white background (#f0f0ed) to reduce eye strain, while Dark mode utilizes a deep navy-black (#07090f) for maximum contrast and focus on data.
- **Sidebar:** Specifically differentiated from the main background to anchor the navigation hierarchy.

## Typography
This design system employs a dual-font strategy:
1. **Syne:** Used exclusively for KPIs, brand elements, and primary section headings. Its distinctive, wide-set geometric forms provide a "high-tech" editorial feel.
2. **Inter (System-style):** Used for all functional UI elements, body text, and labels. It ensures maximum readability and platform-native performance.

**KPI Styling:** Values should be large, bold Syne glyphs, paired with tiny, uppercase labels (body-sm or label-caps) in muted tones to emphasize the data priority.

## Layout & Spacing
The layout follows a **Fixed Sidebar + Fluid Content** model.

- **Sidebar:** A constant 240px navigation rail on the left.
- **Grid:** A 12-column responsive fluid grid for the main content area.
- **Breakpoints:** 
  - Mobile (<768px): Sidebar collapses to a drawer; container padding reduces to 1rem.
  - Tablet (768px - 1024px): 2-column card layouts.
  - Desktop (>1024px): Full 12-column visibility.
- **Spacing Rhythm:** Based on an 8px (0.5rem) base unit to ensure alignment across complex data tables and nested dashboard components.

## Elevation & Depth
Depth is communicated through **Tonal Layering** and **Low-Contrast Outlines**.

- **Level 0 (Background):** Solid `var(--bg)`.
- **Level 1 (Cards/Surfaces):** `var(--surface)` with a subtle 1px border (`#e2e8f0` in light mode).
- **Shadows:** Use a single, soft ambient shadow for interactive cards: `0 4px 6px -1px rgb(0 0 0 / 0.1), 0 2px 4px -2px rgb(0 0 0 / 0.1)`.
- **Sidebar:** No shadow; depth is created via a distinct background color (`var(--sidebar)`) to separate navigation from content.

## Shapes
The shape language is "Hyper-Softened Professional." 

Standard elements use a base radius of **10px** (rounded-md), while larger containers like cards and main dashboard sections utilize **14px** (rounded-lg) to create a friendly, accessible silhouette that contrasts against the technical sharpness of the Syne typeface. Navigational hover states and chips should use a slightly more conservative 8px radius.

## Components
- **Buttons:** Primary buttons use `var(--accent)` with white text. Hover states should darken the background color by 10%.
- **Cards:** Must feature `var(--surface)` background, a 1px border, and 14px corner radius. Padding should be consistent at `1.5rem`.
- **Navigation Items:** Sidebar buttons require a clear active state using a subtle background shift or a left-aligned 4px accent border.
- **KPI Blocks:** A vertical stack consisting of a `label-caps` muted title on top and a large `kpi-value` in Syne underneath.
- **Inputs:** Fields should have a 1px border, 10px corner radius, and a 2px `var(--accent)` ring on focus.
- **Success/Danger Badges:** Small chips with 20% opacity of the semantic color for the background and 100% opacity for the text.