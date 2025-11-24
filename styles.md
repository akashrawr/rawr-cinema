# Cinema Booking System - Styling Guide

## Color Palette

The application uses a professional dark theme with the following color scheme:

| Color Name | Hex Code | RGB | Usage |
|------------|----------|-----|-------|
| Primary Black | `#000000` | (0,0,0) | Main background color |
| Primary Blue | `#163756` | (22,55,86) | Navigation, borders, accents |
| Primary Red | `#b50101` | (181,1,1) | Buttons, highlights, statistics |
| Primary Dark Red | `#471212` | (71,18,18) | Button hover states, error backgrounds |
| Primary White | `#ffffff` | (255,255,255) | Text, form inputs |

## Tailwind CSS Configuration

```javascript
tailwind.config = {
    theme: {
        extend: {
            colors: {
                'primary-black': '#000000',
                'primary-blue': '#163756',
                'primary-red': '#b50101',
                'primary-dark-red': '#471212',
                'primary-white': '#ffffff'
            }
        }
    }
}
```

## Design Principles

### 1. Professional & Clean
- No emojis or decorative elements
- Clean borders and structured layouts
- Consistent spacing and typography

### 2. Border Usage
- **Primary Blue borders** (`border-primary-blue`) for cards, containers, and section divisions
- **Primary Red borders** (`border-primary-red`) for buttons and interactive elements
- Rounded corners with `rounded-lg` for modern appearance

### 3. Background Patterns
- **Main Background**: `bg-primary-black` for the body
- **Card Backgrounds**: `bg-primary-blue bg-opacity-10` for subtle contrast
- **Hover Effects**: `hover:bg-opacity-20` for interactive feedback

## Component Styling Guidelines

### Navigation Bar
```html
<nav class="bg-primary-blue border-b border-primary-blue">
```
- Solid primary blue background
- Bottom border for definition
- White text for contrast

### Cards & Containers
```html
<div class="border border-primary-blue rounded-lg p-6 bg-primary-blue bg-opacity-10 hover:bg-opacity-20 transition duration-200">
```
- Primary blue border with rounded corners
- Semi-transparent blue background
- Hover effects with smooth transitions
- Consistent padding

### Buttons
```html
<!-- Primary Button -->
<button class="bg-primary-red hover:bg-primary-dark-red text-primary-white font-semibold py-2 px-4 rounded border border-primary-red transition duration-200">

<!-- Secondary/Link Button -->
<a class="text-primary-blue hover:text-white transition duration-200 border-b border-primary-blue hover:border-white">
```

### Form Elements
```html
<input class="w-full px-3 py-2 border border-primary-blue rounded-md bg-primary-black text-primary-white focus:outline-none focus:ring-2 focus:ring-primary-blue focus:border-transparent">
```
- Black background with white text
- Blue borders and focus rings
- Consistent padding and sizing

### Typography
- **Headers**: `text-primary-white` with varying font weights
- **Body Text**: `text-gray-300` for secondary information
- **Links**: `text-primary-blue` with hover effects

## Layout Structure

### Grid Systems
```html
<!-- Dashboard Cards -->
<div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">

<!-- Statistics -->
<div class="grid grid-cols-1 md:grid-cols-4 gap-4">
```

### Spacing
- **Container Padding**: `px-4 py-8` for main content areas
- **Card Padding**: `p-6` or `p-8` for content cards
- **Form Spacing**: `space-y-6` for form elements
- **Grid Gaps**: `gap-6` for card grids, `gap-4` for smaller elements

### Responsive Design
- Mobile-first approach with responsive breakpoints
- `md:` prefix for tablet and up
- `lg:` prefix for desktop and up

## State Styling

### Success Messages
```html
<div class="mb-4 p-3 border border-green-500 rounded bg-green-900 bg-opacity-20">
    <p class="text-green-400 text-sm">Success message</p>
</div>
```

### Error Messages
```html
<div class="mb-4 p-3 border border-primary-red rounded bg-primary-dark-red bg-opacity-20">
    <p class="text-primary-red text-sm">Error message</p>
</div>
```

### Loading/Disabled States
```html
<button class="opacity-50 cursor-not-allowed" disabled>
```

## Animation & Transitions

### Standard Transitions
```html
class="transition duration-200"
```
- Used for hover effects, color changes
- 200ms duration for smooth interactions

### Hover Effects
```html
class="hover:bg-primary-dark-red hover:text-white"
```
- Consistent hover states across components
- Color shifts for feedback

## Implementation Notes

### CDN Usage
```html
<script src="https://cdn.tailwindcss.com"></script>
```
- Using Tailwind CSS via CDN for rapid development
- Custom config injected via script tag

### Template Structure
```
templates/
├── index.html          # Landing page
├── login.html          # Authentication
└── admin/
    ├── dashboard.html  # Main admin interface
    └── create-admin.html # Admin management
```

### Consistent Header Structure
```html
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Page Title - Cinema Booking System</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <script>
        // Tailwind config with custom colors
    </script>
</head>
```

## Best Practices

1. **Consistency**: Use the same color classes throughout the application
2. **Accessibility**: Maintain proper contrast ratios with dark theme
3. **Responsiveness**: Always consider mobile-first design
4. **Performance**: Minimize custom CSS, leverage Tailwind utilities
5. **Maintainability**: Use semantic class names and consistent patterns

## Future Considerations

- Consider moving to a build process for Tailwind CSS in production
- Implement dark/light theme toggle if needed
- Add loading spinners and micro-interactions
- Consider component-based architecture for reusable elements