export type VehicleCategory = "CAR" | "TRUCK" | "BUS";

export type Vehicle = {
  id: number;
  chassisNumber: string;
  engineNumber: string;
  registrationNumber: string;
  category: VehicleCategory;
  status: "PENDING" | "APPROVED" | "REJECTED";
  ownerName: string;
  tagId: string | null;
};
