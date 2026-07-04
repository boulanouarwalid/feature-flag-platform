import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { I18nProvider } from './i18n';
import Layout from './components/Layout';
import FeatureList from './components/FeatureList';
import Domains from './components/Domains';
import Dashboard from './components/Dashboard';
import EvaluateWidget from './components/EvaluateWidget';

const queryClient = new QueryClient({
  defaultOptions: { queries: { retry: 1, refetchOnWindowFocus: false } },
});

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <I18nProvider>
        <BrowserRouter>
          <Routes>
            <Route element={<Layout />}>
              <Route path="/" element={<FeatureList />} />
              <Route path="/domains" element={<Domains />} />
              <Route path="/dashboard" element={<Dashboard />} />
              <Route path="/evaluate" element={<EvaluateWidget />} />
            </Route>
          </Routes>
        </BrowserRouter>
      </I18nProvider>
    </QueryClientProvider>
  );
}
