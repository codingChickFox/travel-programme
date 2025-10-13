# Frontend Build Setup

## Overview

This frontend application uses **Create React App (CRA)** with **react-scripts** for all build and development operations. There are **no custom webpack configurations** in this project.

## Build Tool

- **Primary Tool**: `react-scripts` (Create React App)
- **Bundler**: Webpack (managed internally by react-scripts)
- **No Custom Configuration**: The project uses the standard CRA setup without ejecting or custom webpack configs

## Available Scripts

All build and development scripts use `react-scripts`:

```json
{
  "start": "react-scripts start",      // Development server
  "build": "react-scripts build",      // Production build
  "test": "react-scripts test",        // Run tests
  "eject": "react-scripts eject"       // ⚠️ One-way operation to expose configs
}
```

## Why No Custom Webpack?

This project intentionally uses the standard Create React App setup because:

1. **Simplicity**: No need to maintain custom webpack configurations
2. **Best Practices**: CRA is maintained by the React team with industry best practices
3. **Automatic Updates**: Webpack and related dependencies are updated automatically with react-scripts
4. **Zero Configuration**: Works out of the box with sensible defaults

## Build Process

### Development
```bash
npm start
```
- Starts development server on http://localhost:3000
- Hot module replacement enabled
- Source maps for debugging

### Production
```bash
npm run build
```
- Creates optimized production build in `build/` directory
- Code splitting and tree shaking
- Minified and optimized assets
- Ready for deployment

## Dependencies

Webpack and related build tools are **transitive dependencies** of `react-scripts`:

```
react-scripts@5.0.1
  └── webpack@5.102.1
      └── (other webpack plugins and loaders)
```

These are **not** direct dependencies in `package.json` and are managed entirely by CRA.

## Customization

If customization is needed in the future, consider these options **before ejecting**:

1. **Environment Variables**: Use `.env` files for configuration
2. **Public Directory**: Place static assets in `public/` folder
3. **Proxy**: Configure API proxy in `package.json`
4. **Polyfills**: Add polyfills via `src/index.js`

**⚠️ Avoid Ejecting**: Once you eject (`npm run eject`), you cannot go back. Ejecting exposes all webpack configs but also means you must maintain them manually.

## Verification

To verify the setup:

```bash
# Check react-scripts is installed
npm list react-scripts --depth=0

# Verify webpack is a transitive dependency (not direct)
npm list webpack --depth=0
# Should show: (empty) - meaning it's not a direct dependency

# Check webpack comes from react-scripts
npm list webpack --depth=1
# Should show: react-scripts -> webpack
```

## References

- [Create React App Documentation](https://create-react-app.dev/)
- [React Scripts GitHub](https://github.com/facebook/create-react-app/tree/main/packages/react-scripts)
- [CRA User Guide](https://create-react-app.dev/docs/getting-started)
