export interface EmployeeRequest {
  employeeCode: string;
  employeeNameEnglish: string;
  employeeNameTamil: string;
  designation: string;
  department: string;
  dateOfJoining: string; // YYYY-MM-DD 
  mobileNumber?: string | null;
  email?: string | null;
  remarks?: string | null;
  appointmentOrderPath?: string | null;
}

export interface Employee extends EmployeeRequest {
  id: string; // UUID
  createdAt: string;
  updatedAt: string;
}

export interface AppError {
  status: number;
  message: string;
  originalError: any;
}
