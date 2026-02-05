import React from "react";
import { useTranslation } from "react-i18next";
import { localeConfig } from "./locale.ts";
import { LocaleContext } from "./LocaleContext.tsx";

interface LocaleProviderProps {
    children: React.ReactNode;
}

export const LocaleProvider = ({ children }: LocaleProviderProps) => {
    const { i18n } = useTranslation();
    const cfg = localeConfig(i18n.language);

    return <LocaleContext.Provider value={cfg}>{children}</LocaleContext.Provider>;
};