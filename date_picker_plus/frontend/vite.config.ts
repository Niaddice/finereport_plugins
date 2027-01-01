import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import path from 'node:path';

export default defineConfig({
  plugins: [vue()],
  define: {
    'process.env.NODE_ENV': JSON.stringify('production'),
    __VUE_OPTIONS_API__: true,
    __VUE_PROD_DEVTOOLS__: false,
    __VUE_PROD_HYDRATION_MISMATCH_DETAILS__: false,
  },
  build: {
    outDir: path.resolve(__dirname, '../src/main/resources/com/fr/plugin/daterange/web'),
    emptyOutDir: true,
    cssCodeSplit: false,
    lib: {
      entry: path.resolve(__dirname, 'src/index.ts'),
      name: 'FRAntDateRangePickerBundle',
      formats: ['iife'],
      fileName: () => 'ant-daterangepicker.iife.js',
    },
    rollupOptions: {
      output: {
        assetFileNames: (assetInfo) => {
          if (assetInfo.name && assetInfo.name.endsWith('.css')) {
            return 'ant-daterangepicker.css';
          }
          return 'assets/[name][extname]';
        },
        inlineDynamicImports: true,
      },
    },
    target: 'chrome75',
    cssTarget: 'chrome75',
    minify: 'esbuild',
  },
  test: {
    environment: 'happy-dom',
    globals: true,
  },
});
