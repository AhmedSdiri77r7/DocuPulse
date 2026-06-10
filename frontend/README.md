# PaperFlow - Technical Test Delivery (Frontend)

## Overview
PaperFlow is the frontend for the technical test:
- Admin upload and intake review
- Regenerate actions (title/body/summary)
- Publication action
- Public article list/detail with FR vs other language grouping

## Prerequisites
- Node.js 18+
- npm 9+

## Environment
Edit src/environments/environment.ts and set apiBaseUrl to the backend API.

Default expected API:
- http://localhost:8080

## Install
```bash
npm install
```

## Run in development
```bash
npm start
```

App URL:
- http://localhost:4200

## Build
```bash
npm run build
```

## Main routes
- /admin/upload
- /admin/intake/:id
- /public/articles/fr
- /public/articles/other
- /public/articles/:slug

## Notes
- Frontend API mapping was aligned with backend DTO contracts.
- Regenerate and publish actions refresh intake details after server response.
- Current build shows an Angular bundle budget warning, non-blocking for the test.

## Delivery checklist
- Backend running on port 8080
- Frontend running on port 4200
- End-to-end demo validated (upload -> review -> regenerate -> publish -> public display)
