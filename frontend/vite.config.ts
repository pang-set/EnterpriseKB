import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import path from 'path';

export default defineConfig({
    plugins: [react()],
    resolve: {
        alias: {
            '@': path.resolve(__dirname, 'src'),
        },
    },
    server: {
        port: 5173,
        host: true,
        proxy: {
            '/api/auth': {
                target: 'http://localhost:8081',
                changeOrigin: true,
            },
            '/api/kb': {
                target: 'http://localhost:8082',
                changeOrigin: true,
            },
            '/api/ai': {
                target: 'http://localhost:8083',
                changeOrigin: true,
            },
        },
    },
});
