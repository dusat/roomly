import { Button, Card, Center, Stack, Text, Title } from "@mantine/core";
import { Link } from "react-router";
import { PageContainer } from "../../shared/ui/PageContainer.tsx";
import { useTranslation } from "react-i18next";

export const NotFoundPage = () => {
    const { t: transl } = useTranslation();

    return (
        <PageContainer>
            <Center style={{ minHeight: "calc(100vh - 64px)" }}>
                <Card withBorder radius="xl" p="xl" w={520}>
                    <Stack gap="sm">
                        <Title order={2}>
                            {transl("pages.notFound.title")}
                        </Title>

                        <Text c="dimmed">
                            {transl("pages.notFound.message")}
                        </Text>

                        <Button component={Link} to="/" variant="light">
                            {transl("pages.notFound.actions.backHome")}
                        </Button>
                    </Stack>
                </Card>
            </Center>
        </PageContainer>
    );
};