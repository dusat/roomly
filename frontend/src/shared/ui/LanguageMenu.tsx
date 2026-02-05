import { ActionIcon, Group, Menu, Text } from "@mantine/core";
import { IconChevronDown, IconLanguage } from "@tabler/icons-react";
import { useTranslation } from "react-i18next";
import type { AppLanguage } from "../../i18n/locale.ts";
import { normalizeLang } from "../../i18n/locale.ts";

const LABEL: Record<AppLanguage, string> = {
    cs: "CS",
    en: "EN",
};

export const LanguageMenu = () => {
    const { t: transl, i18n } = useTranslation();
    const current = normalizeLang(i18n.language);
    const other: AppLanguage = current === "cs" ? "en" : "cs";
    const changeTo = async (lng: AppLanguage) => {
        if (lng === current) return;
        await i18n.changeLanguage(lng);
        localStorage.setItem("i18nextLng", lng);
    };

    return (
        <Menu position="bottom-end" withinPortal>
            <Menu.Target>
                <ActionIcon
                    variant="subtle"
                    aria-label="Language"
                    size="lg"
                >
                    <Group gap={6}>
                        <IconLanguage size={18} />
                        <Text fw={700} size="sm">
                            {LABEL[current]}
                        </Text>
                        <IconChevronDown size={16} />
                    </Group>
                </ActionIcon>
            </Menu.Target>
            <Menu.Dropdown>
                <Menu.Label>{transl("layout.appShell.language")}</Menu.Label>
                <Menu.Item onClick={() => void changeTo(other)}>
                    {LABEL[other]}
                </Menu.Item>
            </Menu.Dropdown>
        </Menu>
    );
};