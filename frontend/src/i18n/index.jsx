import { createContext, useContext, useState, useCallback } from 'react';
import en from './en.json';
import fr from './fr.json';

const locales = { en, fr };

const I18nContext = createContext();

export function I18nProvider({ children }) {
  const [lang, setLang] = useState(() => {
    return navigator.language.startsWith('fr') ? 'fr' : 'en';
  });

  const t = useCallback(
    (key) => {
      const msg = locales[lang]?.[key];
      return msg !== undefined ? msg : locales.en[key] || key;
    },
    [lang]
  );

  return (
    <I18nContext.Provider value={{ lang, setLang, t }}>
      {children}
    </I18nContext.Provider>
  );
}

export function useI18n() {
  return useContext(I18nContext);
}
