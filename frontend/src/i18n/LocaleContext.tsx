import { createContext, useContext } from "react";
import { type LocaleConfig } from "./locale";

export const LocaleContext = createContext<LocaleConfig | null>(null);

export const useLocaleConfig = (): LocaleConfig => {
    const context = useContext(LocaleContext);
    if (!context) throw new Error("useLocaleConfig must be used within LocaleProvider");
    return context;
};