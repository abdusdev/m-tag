import classes from "./RegistrationPlate.module.css";

export function RegistrationPlate({
  number,
  size = "sm",
}: {
  number: string;
  size?: "sm" | "md" | "lg";
}) {
  return (
    <span className={`${classes.plate} ${classes[size]}`}>
      <span className={classes.band} aria-hidden />
      <span className={classes.number}>{number}</span>
    </span>
  );
}
