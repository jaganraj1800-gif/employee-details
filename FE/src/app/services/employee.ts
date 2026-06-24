import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { catchError, Observable, throwError } from 'rxjs';
import { Employee, EmployeeRequest } from '../models/employee';
import { parseError } from '../utility/error-handler';

@Injectable({
  providedIn: 'root',
})
export class EmployeeService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/v1/employees';

  createEmployee(request: EmployeeRequest): Observable<Employee> {
    return this.http.post<Employee>(`${this.apiUrl}/create`, request).pipe(
      catchError((err) => throwError(() => parseError(err)))
    );
  }

  getEmployees(): Observable<Employee[]> {
    return this.http.get<Employee[]>(`${this.apiUrl}/list`).pipe(
      catchError((err) => throwError(() => parseError(err)))
    );
  }

  getEmployeeById(id: string): Observable<Employee> {
    return this.http.get<Employee>(`${this.apiUrl}/${id}`).pipe(
      catchError((err) => throwError(() => parseError(err)))
    );
  }

  getEmployeeByCode(code: string): Observable<Employee> {
    return this.http.get<Employee>(`${this.apiUrl}/code/${code}`).pipe(
      catchError((err) => throwError(() => parseError(err)))
    );
  }

  updateEmployee(id: string, request: EmployeeRequest): Observable<Employee> {
    return this.http.put<Employee>(`${this.apiUrl}/${id}`, request).pipe(
      catchError((err) => throwError(() => parseError(err)))
    );
  }

  downloadReport(id: string): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/${id}/report`, { responseType: 'blob' }).pipe(
      catchError((err) => throwError(() => parseError(err)))
    );
  }
}
