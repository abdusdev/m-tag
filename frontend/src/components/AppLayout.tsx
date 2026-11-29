"use client";

import { AppShell, Burger, Button, Group, NavLink, Text, Title } from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";

import { postJson } from "@/lib/api";
import { clearSession, type Role, useSession } from "@/lib/session";

// Sidebar entries. A link with a role is shown only to that role.
const links: { href: string; label: string; role?: Role }[] = [
  { href: "/", label: "Home" },
  { href: "/owner", label: "My vehicles", role: "OWNER" },
  { href: "/owner/wallet", label: "Wallet", role: "OWNER" },
  { href: "/owner/transfers", label: "Transfers", role: "OWNER" },
  { href: "/officer", label: "Pending vehicles", role: "OFFICER" },
  { href: "/officer/transfers", label: "Pending transfers", role: "OFFICER" },
  { href: "/toll", label: "Toll scan" },
];

export function AppLayout({ children }: { children: React.ReactNode }) {
  const [opened, { toggle, close }] = useDisclosure();
  const pathname = usePathname();
  const router = useRouter();
  const session = useSession();
  const visible = links.filter((link) => !link.role || link.role === session?.role);

  async function logOut() {
    // The browser signs out even when the backend cannot be reached
    await postJson("/auth/logout").catch(() => undefined);
    clearSession();
    router.push("/login");
  }

  return (
    <AppShell
      header={{ height: 60 }}
      navbar={{ width: 240, breakpoint: "sm", collapsed: { mobile: !opened } }}
      padding="md"
    >
      <AppShell.Header>
        <Group h="100%" px="md" justify="space-between" wrap="nowrap">
          <Group wrap="nowrap">
            <Burger
              opened={opened}
              onClick={toggle}
              hiddenFrom="sm"
              size="sm"
              aria-label="Toggle navigation"
            />
            <Title order={3} c="teal" lineClamp={1}>
              All in One Plate
            </Title>
          </Group>
          {session && (
            <Group wrap="nowrap">
              <Text size="sm" visibleFrom="sm">
                {session.name}
              </Text>
              <Button variant="light" size="xs" onClick={logOut}>
                Log out
              </Button>
            </Group>
          )}
          {session === null && (
            <Group gap="xs" wrap="nowrap">
              <Button component={Link} href="/login" size="xs">
                Log in
              </Button>
              <Button component={Link} href="/signup" size="xs" variant="light">
                Sign up
              </Button>
            </Group>
          )}
        </Group>
      </AppShell.Header>

      <AppShell.Navbar p="sm">
        {visible.map((link) => (
          <NavLink
            key={link.href}
            component={Link}
            href={link.href}
            label={link.label}
            active={pathname === link.href}
            onClick={close}
          />
        ))}
      </AppShell.Navbar>

      <AppShell.Main>{children}</AppShell.Main>
    </AppShell>
  );
}
