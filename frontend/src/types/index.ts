export type Role = 'ADMIN' | 'DOCTOR' | 'RECEPTIONIST' | 'CLEANER' | 'MAINTENANCE_STAFF';

export type BedStatus = 'FREE' | 'OCCUPIED' | 'RESERVED' | 'CLEANING' | 'DISINFECTING' | 'INSPECTION' | 'MAINTENANCE' | 'BLOCKED';

export interface AuthResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
  userId: string;
  username: string;
  fullName: string;
  email: string;
  role: Role;
}

export interface UserProfile {
  id: string;
  username: string;
  firstName: string;
  lastName: string;
  email: string;
  role: Role;
  phone?: string;
  department?: string;
  specialty?: string;
}

export interface Bed {
  id: string;
  bedNumber: string;
  bedType: string;
  status: BedStatus;
  cleaningStatus: string;
  roomNumber: string;
  wardId: string;
  wardName: string;
  floorName: string;
  patientId?: string;
  patientName?: string;
  reservationId?: string;
  reservationPatientName?: string;
  equipment?: Equipment[];
  maintenanceReason?: string;
  updatedAt: string;
}

export interface Equipment {
  id: string;
  serialNumber: string;
  equipmentType: string;
  name: string;
  available: boolean;
  inUse: boolean;
}

export interface Patient {
  id: string;
  firstName: string;
  lastName: string;
  mrn: string;
  dateOfBirth: string;
  gender: string;
  disease: string;
  emergency: boolean;
  icuRequired: boolean;
  isolationRequired: boolean;
  priority: string;
  inWaitingQueue: boolean;
  age: number;
  fullName: string;
  doctorSpecialty?: string;
  requiredEquipment?: string;
}

export interface Admission {
  id: string;
  patientId: string;
  patientName: string;
  bedId: string;
  bedNumber: string;
  wardName: string;
  status: string;
  admissionDate: string;
  dischargeDate?: string;
  allocationConfidence?: number;
  allocationReasoning?: string;
}

export interface Reservation {
  id: string;
  bedId: string;
  bedNumber: string;
  wardName: string;
  patientId: string;
  patientName: string;
  status: string;
  reservedAt: string;
  expiresAt: string;
}

export interface DashboardStats {
  totalBeds: number;
  freeBeds: number;
  occupiedBeds: number;
  reservedBeds: number;
  cleaningBeds: number;
  maintenanceBeds: number;
  hospitalOccupancy: number;
  patientsWaiting: number;
  emergencyPatients: number;
  todayAdmissions: number;
  todayDischarges: number;
  wardOccupancy: Record<string, number>;
  statusBreakdown: Record<string, number>;
  recentActivity: ActivityFeed[];
}

export interface ActivityFeed {
  action: string;
  description: string;
  username: string;
  timestamp: string;
}

export interface Analytics {
  bedTurnoverRate: number;
  averageStayDays: number;
  wardUtilization: Record<string, number>;
  peakAdmissionHours: Record<number, number>;
  peakDischargeHours: Record<number, number>;
  occupancyTrends: { date: string; occupancyRate: number; occupied: number; total: number }[];
  monthlyAdmissions: Record<string, number>;
  monthlyDischarges: Record<string, number>;
  bedUsageHeatmap: { ward: string; day: string; hour: number; usageCount: number }[];
}

export interface Prediction {
  tomorrowOccupancy: number;
  peakHours: Record<number, number>;
  icuDemand: number;
  expectedBedShortage: number;
  wardUtilizationForecast: Record<string, number>;
  methodology: string;
}

export interface HospitalLayout {
  hospitalId: string;
  hospitalName: string;
  floors: FloorLayout[];
}

export interface FloorLayout {
  id: string;
  floorNumber: number;
  name: string;
  wards: WardLayout[];
}

export interface WardLayout {
  id: string;
  name: string;
  wardType: string;
  capacity: number;
  rooms: RoomLayout[];
}

export interface RoomLayout {
  id: string;
  roomNumber: string;
  beds: Bed[];
}

export interface AllocationResult {
  success: boolean;
  bedId?: string;
  bedNumber?: string;
  wardName?: string;
  confidenceScore?: number;
  reasoning?: string;
  message: string;
  alternatives?: { bedId: string; bedNumber: string; wardName: string; score: number; reasoning: string }[];
}
