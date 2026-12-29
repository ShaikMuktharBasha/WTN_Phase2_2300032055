import {defineConfig} from 'vite';

const proxy={'/api':{target:process.env.WTN_GATEWAY_URL || 'http://localhost:8080',changeOrigin:true}};
export default defineConfig({
  esbuild:{jsx:'automatic'},
  server:{proxy,strictPort:true},
  preview:{proxy,strictPort:true},
  test:{environment:'jsdom',clearMocks:true},
});
