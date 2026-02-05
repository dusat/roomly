import { createBrowserRouter } from "react-router";
import { AppShellLayout } from "../../shared/ui/AppShellLayout.tsx";
import { HomePage } from "../../pages/home/HomePage.tsx";
import { NotFoundPage } from "../../pages/not-found/NotFoundPage.tsx";

export const router = createBrowserRouter([
    {
        element: <AppShellLayout />,
        children: [
            { path: "/", element: <HomePage /> },
            { path: "*", element: <NotFoundPage /> },
        ],
    },
]);