import {defineConfig} from 'vite';
const upstream = {
  target: process.env.WTN_BACKEND_URL || 'http://localhost:8080',
  changeOrigin: true,
  rewrite: path => path.replace(/^\/students-api/, ''),
};
export default defineConfig({
  esbuild: {jsx: 'automatic'},
  server: {proxy: {'/students-api': upstream}},
  preview: {proxy: {'/students-api': upstream}},
});
