import { notifications } from "@mantine/notifications";

export function showSuccess(message: string) {
  notifications.show({ color: "teal", title: "Done", message });
}

export function showError(error: unknown) {
  const message = error instanceof Error ? error.message : "Something went wrong";
  notifications.show({ color: "red", title: "Not done", message });
}
