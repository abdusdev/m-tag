"use client";

import { Alert, Center, Loader } from "@mantine/core";
import { useRouter } from "next/navigation";
import { useEffect } from "react";

import { type Role, useSession } from "@/lib/session";

/** Shows its content only to the given role. Signed-out visitors go to the login page. */
export function RequireRole({ role, children }: { role: Role; children: React.ReactNode }) {
  const session = useSession();
  const router = useRouter();

  useEffect(() => {
    if (session === null) {
      router.replace("/login");
    }
  }, [session, router]);

  if (!session) {
    return (
      <Center mt="xl">
        <Loader />
      </Center>
    );
  }
  if (session.role !== role) {
    return <Alert color="red">This page is for the {role.toLowerCase()} role.</Alert>;
  }
  return children;
}
