import { Badge, Card, Group, Stack, Text, Title } from "@mantine/core";
import { useTranslation } from "react-i18next";


export const HeroSection = () => {
    const { t: transl } = useTranslation();

    return (
        <Card radius="xl" p="xl" withBorder>
            <Stack gap="xs">
                <Title order={1}>{transl("home.hero.title")}</Title>

                <Text c="dimmed">
                    {transl("home.hero.subtitle")}
                </Text>

                <Group gap="xs" mt="sm">
                    <Badge variant="light" radius="md">
                        {transl("home.hero.badges.largeSelection")}
                    </Badge>
                    <Badge variant="light" radius="md">
                        {transl("home.hero.badges.fastSearch")}
                    </Badge>
                    <Badge variant="light" radius="md">
                        {transl("home.hero.badges.easyReservation")}
                    </Badge>
                </Group>
            </Stack>
        </Card>
    );
};
