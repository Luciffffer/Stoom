# Frontend Platform - Standards & Practices

This document outlines the architecture, coding standards, and project structure for the platform's frontend.

## Tech Stack

- **Framework:** React (TypeScript)
- **Build Tool:** Vite
- **Styling:** Tailwind CSS + shadcn/ui
- **State Management & Data Fetching:** TanStack Query (React Query)
- **Icons:** Lucide React

## Project Structure

The project follows a domain-driven structure to ensure scalability and maintainability.

```text
src/
├── api/             # Data fetching layer (TanStack Query)
│   ├── keys/        # Query key factories
│   ├── mutations/   # Mutation hooks
│   └── queries/     # Query hooks
├── components/      # UI components
│   ├── layout/      # Domain-specific components
│   ├── ui/          # Generic primitive components (shadcn/ui)
│   └── security/    # Authentication-related components
├── context/         # React Contexts for global state
├── hooks/           # Reusable custom hooks
├── lib/             # Utility functions and shared configuration
├── model/           # TypeScript interfaces and types
├── pages/           # High-level route components
└── services/        # API service layer (Axios/Fetch calls)
```

## Coding Standards

### 1. Component Organization
- **Pages:** Located in `src/pages/`. Use **PascalCase** for filenames. These components act as the main entry points for routes.
- **Domain Components:** Located in `src/components/layout/[domain]/`. Use **kebab-case** for filenames. These are components specific to a particular feature or page.
- **UI Components:** Located in `src/components/ui/`. These are atomic, reusable components (mostly from shadcn/ui).

### 2. Naming Conventions
- **Files:**
    - Pages: `PascalCase.tsx`
    - Domain Components: `kebab-case.tsx`
    - Hooks: `use-kebab-case.ts`
    - Models: `camelCase.ts`
    - Services: `camelCase.ts`
    - API Layer (Queries/Mutations/Keys): `camelCase.ts`
- **Variables & Functions:** `camelCase`
- **Interfaces & Types:** `PascalCase`

### 3. Data Fetching
We use a tiered approach for data fetching:
1.  **Service Layer (`src/services/`):** Pure functions that make HTTP requests.
2.  **API Layer (`src/api/`):** TanStack Query hooks that wrap services, using centralized keys from `src/api/keys/`.
3.  **Components:** Consume data via the custom hooks from `src/api/queries/` or `src/api/mutations/`.

### 4. Styling
- Use **Tailwind CSS** for all styling.
- Follow the design system established in `tailwind.config.js`.
- Leverage **shadcn/ui** for complex UI patterns like Dialogs, Tabs, and Forms.

### 5. Type Safety
- Every API response and request payload must have a corresponding model in `src/model/`.
- Avoid using `any`. Use strict TypeScript types for all component props and function signatures.