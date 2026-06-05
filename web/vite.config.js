import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
export default defineConfig({
    plugins: [react()],
    server: {
        port: 5173,
        proxy: {
            '/api': 'http://127.0.0.1:7070',
        },
    },
    test: {
        environment: 'jsdom',
        setupFiles: './src/test/setup.ts',
        coverage: {
            provider: 'v8',
            reporter: ['text', 'html'],
            thresholds: {
                lines: 75,
                functions: 75,
                statements: 75,
                branches: 70,
            },
            exclude: ['src/main.tsx', 'src/test/**'],
        },
    },
});
