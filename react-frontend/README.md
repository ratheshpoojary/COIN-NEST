# Pocket Money Tracker — React Frontend

This folder contains a separate React + Vite frontend for the original Java Pocket-Money Tracker.

## Important: original Java source is preserved

The React app was added under `react-frontend/`. Existing Java source files and the original README were not edited by this frontend addition.

## Features

- Dashboard with balance, monthly income, expenses, and budget remaining
- Add, edit, search, filter, delete, and CSV-export income/expense transactions
- Categories, dates, notes, and payment methods
- Create, edit, delete, and contribute to savings goals
- Add, edit, and delete recurring subscriptions
- Monthly budget settings
- Weekly spending chart and category breakdown
- Browser `localStorage` persistence

## Run in VS Code

1. Open the `PocketMoneyTracker` folder in VS Code.
2. Open a terminal.
3. Run:

   ```bash
   cd react-frontend
   npm install
   npm run dev
   ```

4. Open the local URL printed by Vite (usually `http://localhost:5173`).

You need Node.js (LTS) installed. The React frontend does not require changes to or compilation of the Java source.

## Data and Java integration note

This frontend currently stores its data in the browser's local storage. The supplied Java project is a desktop Swing application and does not expose HTTP/API endpoints. Therefore, this React UI is a separate frontend and is not currently connected to the Java objects at runtime.

Connecting React to the Java business logic would require a separate API/integration layer or a deliberate change to the Java project. No such changes have been made here. CSV export is available for transactions.

## Build

```bash
npm run build
```

The production build is generated in `react-frontend/dist/`.
