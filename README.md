# MetaPulse Visualizer

A small audio-reactive visualizer project with a static HTML/JS frontend in `public/` and an optional Java static-file server in `src/App.java`.

## What this repo contains

- `public/` — the static visualizer app served in the browser
- `src/App.java` — an optional Java-based static file server for local testing
- `package.json` — build scripts for Vercel/static deployment
- `vercel.json` — Vercel configuration for static deployment from `dist/`

## Run locally

### Option 1: Serve the static site directly

Open `public/index.html` in a browser or use a local static server.

### Option 2: Run the Java server

Compile and run the Java server from the project root:

```bash
javac -d bin src/App.java
java -cp bin App 9090
```

Then open:

```bash
http://localhost:9090
```

## Build for deployment

Build the static output into `dist/`:

```bash
npm install
npm run build
```

## Deploy to Vercel

This repository is configured for Vercel using `@vercel/static-build`.

```bash
vercel
```

## Notes

- The Java server is a convenience helper and is not required for GitHub Pages or Vercel static deploys.
- Static assets are served from `public/` and copied into `dist/` during build.
