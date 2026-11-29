import "@mantine/core/styles.css";
import "@mantine/notifications/styles.css";
import "@fontsource-variable/overpass";
import "./globals.css";

import { ColorSchemeScript, MantineProvider, mantineHtmlProps } from "@mantine/core";
import { Notifications } from "@mantine/notifications";
import type { Metadata } from "next";

import { AppLayout } from "@/components/AppLayout";
import { theme } from "@/theme";

export const metadata: Metadata = {
  title: "All in One Plate",
  description: "Vehicle registration, ownership transfer, wallet and toll",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en" {...mantineHtmlProps}>
      <head>
        <ColorSchemeScript />
      </head>
      <body>
        <MantineProvider theme={theme}>
          <Notifications />
          <AppLayout>{children}</AppLayout>
        </MantineProvider>
      </body>
    </html>
  );
}
