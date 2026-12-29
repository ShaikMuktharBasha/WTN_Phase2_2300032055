# Day 19 — React HOC Render Props

withLogger for list components and render props for choosing a student.

## Run

With Node 22, run npm install and npm run dev. Open http://localhost:5173. Run npm run build to check the production bundle.

Ordinary components render props directly. withLogger adds a shared logging effect around an existing component. The render prop lets its caller choose the selected student's view.

## Expected output

The console logs both wrapped components. Selecting a student changes the rendered card.

## Execution screenshot

[Captured application](screenshots/execution.png)
