import { Provider } from "react-redux";
import { MantineProvider } from "@mantine/core";
import { RouterProvider } from "react-router";
import { router } from "./router/router.tsx";
import { store } from "./store/store.ts";
import { LocaleProvider } from "../i18n/LocaleProvider.tsx";
import { LocaleSyncProvider } from "../i18n/LocaleSyncProvider.tsx";

export const App = () => {
    return (
        <Provider store={store}>
            <MantineProvider>
                <LocaleProvider>
                    <LocaleSyncProvider>
                        <RouterProvider router={router} />
                    </LocaleSyncProvider>
                </LocaleProvider>
            </MantineProvider>
        </Provider>
    );
};