import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { App } from '@presentation/App';
import { ThemeProvider } from '@presentation/theme/ThemeProvider';
import './styles/global.css';

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <ThemeProvider>
      <App />
    </ThemeProvider>
  </StrictMode>,
);
