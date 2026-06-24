import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, AbstractControl } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { EmployeeService } from '../../services/employee';
import { handleFileSelection, handleTamilInput } from '../../utility/employee-helpers';
import { AppError } from '../../models/employee';

// Validator to ensure the date of joining is in the past or present
const pastOrPresentValidator = (control: AbstractControl) =>
  control.value && new Date(control.value).setHours(0, 0, 0, 0) > new Date().setHours(0, 0, 0, 0) ? { futureDate: true } : null;

@Component({
  selector: 'app-employee-edit',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './employee-edit.html',
  styleUrl: './employee-edit.css',
})
export class EmployeeEdit implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly employeeService = inject(EmployeeService);
  private readonly http = inject(HttpClient);

  // Form Group
  protected readonly employeeForm: FormGroup;

  // State Management Signals
  protected employeeId!: string;
  protected readonly isLoading = signal(true);
  protected readonly isSubmitting = signal(false);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly successMessage = signal<string | null>(null);

  // File upload state signals
  protected readonly fileName = signal<string | null>(null);
  protected readonly fileError = signal<string | null>(null);

  // Designation dropdown options
  protected readonly designations: string[] = [
    'Software Engineer',
    'Senior Software Engineer',
    'Tech Lead',
    'Project Manager',
    'Architect',
    'QA Analyst',
    'DevOps Engineer',
    'HR Generalist',
    'Product Manager',
    'System Administrator'
  ];

  constructor() {
    this.employeeForm = this.fb.group({
      employeeCode: ['', [Validators.required, Validators.maxLength(50)]],
      employeeNameEnglish: ['', [Validators.required, Validators.maxLength(255)]],
      employeeNameTamil: ['', [Validators.required, Validators.maxLength(255)]],
      designation: ['', [Validators.required]],
      department: ['', [Validators.required, Validators.maxLength(100)]],
      dateOfJoining: ['', [Validators.required, pastOrPresentValidator]],
      mobileNumber: ['', [Validators.pattern('^[0-9]{10}$')]],
      email: ['', [Validators.email, Validators.maxLength(255)]],
      remarks: ['', [Validators.maxLength(2000)]],
      appointmentOrderPath: ['']
    });
  }

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (!idParam) {
      this.errorMessage.set('No employee ID was found in the path.');
      this.isLoading.set(false);
      return;
    }

    this.employeeId = idParam;
    this.loadEmployeeData();
  }

  private loadEmployeeData(): void {
    this.isLoading.set(true);
    this.employeeService.getEmployeeById(this.employeeId).subscribe({
      next: (emp) => {
        this.employeeForm.patchValue({
          employeeCode: emp.employeeCode,
          employeeNameEnglish: emp.employeeNameEnglish,
          employeeNameTamil: emp.employeeNameTamil,
          designation: emp.designation,
          department: emp.department,
          dateOfJoining: emp.dateOfJoining,
          mobileNumber: emp.mobileNumber || '',
          email: emp.email || '',
          remarks: emp.remarks || '',
          appointmentOrderPath: emp.appointmentOrderPath || ''
        });

        if (emp.appointmentOrderPath) {
          const parts = emp.appointmentOrderPath.split('/');
          this.fileName.set(parts[parts.length - 1]);
        }

        this.isLoading.set(false);
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set('Failed to load employee details. It might have been deleted or the backend is offline.');
        console.error('Error fetching employee details:', err);
      }
    });
  }

  // Helper method to check validation error
  protected isFieldInvalid(fieldName: string): boolean {
    const control = this.employeeForm.get(fieldName);
    return !!(control && control.invalid && (control.dirty || control.touched));
  }

  // Handle file upload and validation
  protected onFileSelected(event: Event): void {
    handleFileSelection(event, this.fileName, this.fileError, this.employeeForm);
  }

  // Real-time Tamil transliteration on type
  protected onTamilInput(event: Event): void {
    handleTamilInput(event, this.http, this.employeeForm);
  }

  // Submit the form
  protected onSubmit(): void {
    if (this.employeeForm.invalid) {
      this.employeeForm.markAllAsTouched();
      return;
    }

    this.isSubmitting.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    const formValues = { ...this.employeeForm.value };

    // Format optional empty strings to null for backend mapping
    if (formValues.mobileNumber) formValues.mobileNumber = formValues.mobileNumber.trim();
    else formValues.mobileNumber = null;

    if (formValues.email) formValues.email = formValues.email.trim();
    else formValues.email = null;

    if (formValues.remarks) formValues.remarks = formValues.remarks.trim();
    else formValues.remarks = null;

    if (!formValues.appointmentOrderPath) {
      formValues.appointmentOrderPath = null;
    }

    this.employeeService.updateEmployee(this.employeeId, formValues).subscribe({
      next: (response) => {
        this.isSubmitting.set(false);
        this.successMessage.set(`Employee '${response.employeeNameEnglish}' updated successfully! Redirecting...`);

        setTimeout(() => {
          this.router.navigate(['/employee/list']);
        }, 2000);
      },
      error: (err: AppError) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.message);
      }
    });
  }
}
