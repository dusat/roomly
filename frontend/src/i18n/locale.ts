export type AppLanguage = "cs" | "en";

export interface LocaleConfig {
    appLanguage: AppLanguage;
    intlLanguage: string;
    mantineLanguage: string;
}

export const normalizeLang = (lng: string): AppLanguage => {
    if (lng.toLowerCase().startsWith("cs")) return "cs";
    return "en";
};

export const localeConfig = (lng: string): LocaleConfig => {
    const lang = normalizeLang(lng);
    return lang === "cs"
        ? { appLanguage: "cs", intlLanguage: "cs-CZ", mantineLanguage: "cs" }
        : { appLanguage: "en", intlLanguage: "en-US", mantineLanguage: "en" };
};