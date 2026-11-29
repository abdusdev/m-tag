"use client";

import { AppShell, Burger, Container, Group, NavLink, Text, Title } from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import {
  IconArrowsExchange,
  IconCar,
  IconChecklist,
  IconFileCheck,
  IconHome,
  IconScan,
  IconWallet,
  type Icon,
} from "@tabler/icons-react";
import Link from "next/link";
import { usePathname } from "next/navigation";

import { type Role, useSession } from "@/lib/session";

import classes from "./AppLayout.module.css";
import { RegistrationPlate } from "./RegistrationPlate";
import { UserMenu } from "./UserMenu";

// Sidebar entries. A link with a role is shown only to that role, and a guest link only to
// signed-out visitors: the toll booth is a roadside device, not something a user operates.
const links: { href: string; label: string; icon: Icon; role?: Role; guestOnly?: boolean }[] = [
  { href: "/", label: "Home", icon: IconHome },
  { href: "/owner", label: "My vehicles", icon: IconCar, role: "OWNER" },
  { href: "/owner/wallet", label: "Wallet", icon: IconWallet, role: "OWNER" },
  { href: "/owner/transfers", label: "Transfers", icon: IconArrowsExchange, role: "OWNER" },
  { href: "/officer", label: "Pending vehicles", icon: IconChecklist, role: "OFFICER" },
  { href: "/officer/transfers", label: "Pending transfers", icon: IconFileCheck, role: "OFFICER" },
  { href: "/toll", label: "Toll booth (demo)", icon: IconScan, guestOnly: true },
];

export function AppLayout({ children }: { children: React.ReactNode }) {
  const [opened, { toggle, close }] = useDisclosure();
  const pathname = usePathname();
  const session = useSession();
  const visible = links.filter(
    (link) => (!link.role || link.role === session?.role) && (!link.guestOnly || session === null),
  );

  return (
    <AppShell
      header={{ height: 68 }}
      navbar={{ width: 260, breakpoint: "sm", collapsed: { mobile: !opened } }}
      padding={{ base: "md", md: "xl" }}
    >
      <AppShell.Header>
        <Group h="100%" px="md" justify="space-between" wrap="nowrap">
          <Group wrap="nowrap" gap="sm">
            <Burger
              opened={opened}
              onClick={toggle}
              hiddenFrom="sm"
              size="sm"
              aria-label="Toggle navigation"
            />
            <Link href="/" className={classes.brand}>
              <RegistrationPlate number="AIO" />
              <Title order={4} visibleFrom="xs">
                All in One Plate
              </Title>
            </Link>
          </Group>
          <UserMenu />
        </Group>
      </AppShell.Header>

      <AppShell.Navbar p="md" className={classes.navbar}>
        <AppShell.Section grow>
          {visible.map((link) => (
            <NavLink
              key={link.href}
              component={Link}
              href={link.href}
              label={link.label}
              leftSection={<link.icon size={20} stroke={1.8} />}
              active={pathname === link.href}
              onClick={close}
              className={classes.link}
            />
          ))}
        </AppShell.Section>
        <Text size="xs" className={classes.note}>
          Prototype. Identity, dues and payment checks are simulated.
        </Text>
      </AppShell.Navbar>

      <AppShell.Main>
        <Container size={1100} px={0}>
          {children}
        </Container>
      </AppShell.Main>
    </AppShell>
  );
}
