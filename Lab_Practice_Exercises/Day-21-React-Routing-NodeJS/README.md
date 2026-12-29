# Day 21 — React Routing NodeJS

Nested student routes and a Node HTTP server.

## Run

With Node 22, run npm install and npm run dev. Open http://localhost:5173. Run npm run build to check the production bundle.

Run npm run server separately. GET http://localhost:3001/students streams JSON from disk. The server imports an ES module, initializes the file with a Buffer and uses a stream for responses.

## Expected output

Click a student link and reload its URL to see the selected record.

## Execution screenshot

[Captured application](screenshots/execution.png)
