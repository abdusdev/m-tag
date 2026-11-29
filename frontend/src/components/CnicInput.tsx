import { TextInput, type TextInputProps } from "@mantine/core";

/** Keeps only digits and adds the dashes: 12345-1234567-1. */
function formatCnic(value: string) {
  const digits = value.replace(/\D/g, "").slice(0, 13);
  return [digits.slice(0, 5), digits.slice(5, 12), digits.slice(12)].filter(Boolean).join("-");
}

type Props = Omit<TextInputProps, "onChange"> & { onChange: (cnic: string) => void };

export function CnicInput({ onChange, ...props }: Props) {
  return (
    <TextInput
      inputMode="numeric"
      placeholder="12345-1234567-1"
      {...props}
      onChange={(event) => onChange(formatCnic(event.currentTarget.value))}
    />
  );
}
