import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, AbstractControl } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { EmployeeService } from '../../services/employee';
import { handleFileSelection, handleTamilInput } from '../../utility/employee-helpers';
import { AppError } from '../../models/employee';

// Validator to ensure the date of joining is in the past or present
const pastOrPresentValidator = (control: AbstractControl) =>
  control.value && new Date(control.value).setHours(0, 0, 0, 0) > new Date().setHours(0, 0, 0, 0) ? { futureDate: true } : null;

@Component({
  selector: 'app-employee-create',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './employee-create.html',
  styleUrl: './employee-create.css',
})
export class EmployeeCreate {
  private readonly fb = inject(FormBuilder);
  private readonly employeeService = inject(EmployeeService);
  private readonly router = inject(Router);
  private readonly http = inject(HttpClient);

  // Form Group
  protected readonly employeeForm: FormGroup;

  // State Management Signals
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

  // Helper method to check validation error
  protected isFieldInvalid(fieldName: string): boolean {
    const control = this.employeeForm.get(fieldName);
    return !!(control && control.invalid && (control.dirty || control.touched));
  }

  // Handle file upload and validation
  protected onFileSelected(event: Event): void {
    handleFileSelection(event, this.fileName, this.fileError, this.employeeForm);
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
    formValues.mobileNumber = formValues.mobileNumber?.trim() || null;
    formValues.email = formValues.email?.trim() || null;
    formValues.remarks = formValues.remarks?.trim() || null;
    formValues.appointmentOrderPath = formValues.appointmentOrderPath?.trim() || null;

    this.employeeService.createEmployee(formValues).subscribe({
      next: (response) => {
        this.isSubmitting.set(false);
        this.successMessage.set(`Employee '${response.employeeNameEnglish}' registered successfully! Redirecting...`);
        this.employeeForm.reset();
        this.fileName.set(null);

        // Redirect to list page after 2 seconds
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

  protected onTamilInput(event: Event): void {
    handleTamilInput(event, this.http, this.employeeForm);
  }
}
