import { AppShell, Box, Button, Container, Group, Text, Modal } from "@mantine/core";
import { Outlet } from "react-router";
import { useState } from "react";
import { FeatureUnavailable } from "./FeatureUnavailable.tsx";
import { LanguageMenu } from "./LanguageMenu.tsx";
import { useTranslation } from "react-i18next";

export const AppShellLayout = () => {
    const [showDemoModal, setShowDemoModal] = useState(false);
    const { t: transl } = useTranslation();

    return (
        <AppShell header={{ height: 64 }} padding="md">
            <AppShell.Header>
                <Container size="lg" h="100%">
                    <Group h="100%" justify="space-between">
                        <Group gap="sm">
                            <Box
                                w={32}
                                h={32}
                                style={{
                                    borderRadius: 10,
                                    background: "var(--mantine-color-blue-filled)",
                                }}
                            />
                            <Text fw={800} size="lg">
                                {transl("layout.appShell.brand")}
                            </Text>
                        </Group>

                        <Group gap="xs">
                            <LanguageMenu />
                            <Button variant="subtle" onClick={() => setShowDemoModal(true)}>
                                {transl("layout.appShell.actions.myReservations")}
                            </Button>
                            <Button variant="light" onClick={() => setShowDemoModal(true)}>
                                {transl("layout.appShell.actions.login")}
                            </Button>
                        </Group>
                    </Group>
                </Container>
            </AppShell.Header>

            <AppShell.Main>
                <Outlet />
            </AppShell.Main>

            <Modal
                opened={showDemoModal}
                onClose={() => setShowDemoModal(false)}
                centered
                size="md"
                overlayProps={{ blur: 3 }}
                withCloseButton
            >
                <FeatureUnavailable showBackHome={false} />
            </Modal>
        </AppShell>
    );
};
