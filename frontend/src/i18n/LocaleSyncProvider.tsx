import React from "react";
import { DatesProvider } from "@mantine/dates";
import { useLocaleConfig } from "./LocaleContext.tsx";

interface LocaleSyncProviderProps {
    children: React.ReactNode;
}

export const LocaleSyncProvider = ({ children }: LocaleSyncProviderProps) => {
    const cfg = useLocaleConfig();

    return (
        <DatesProvider settings={{ locale: cfg.mantineLanguage }}>
            {children}
        </DatesProvider>
    );
};