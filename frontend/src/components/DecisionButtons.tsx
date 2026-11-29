"use client";

import { Button, Group } from "@mantine/core";
import { useState } from "react";

import { postJson } from "@/lib/api";
import { showError, showSuccess } from "@/lib/notify";

/** Approve and Reject for anything the backend exposes as `{path}/approve` and `{path}/reject`. */
export function DecisionButtons({
  path,
  onDone,
  canApprove = true,
}: {
  path: string;
  onDone: () => void;
  canApprove?: boolean;
}) {
  const [busy, setBusy] = useState(false);

  async function decide(decision: "approve" | "reject") {
    setBusy(true);
    try {
      await postJson(`${path}/${decision}`);
      showSuccess(decision === "approve" ? "Approved" : "Rejected");
    } catch (error) {
      showError(error);
    } finally {
      setBusy(false);
      onDone();
    }
  }

  return (
    <Group gap="xs" wrap="nowrap">
      <Button size="xs" loading={busy} disabled={!canApprove} onClick={() => decide("approve")}>
        Approve
      </Button>
      <Button size="xs" color="red" variant="light" loading={busy} onClick={() => decide("reject")}>
        Reject
      </Button>
    </Group>
  );
}
