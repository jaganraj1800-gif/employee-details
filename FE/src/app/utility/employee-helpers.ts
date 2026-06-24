import { WritableSignal } from '@angular/core';
import { FormGroup } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

/**
 * Utility function to handle file upload selection and validation.
 * Supports basic type check as well as deep magic byte check for PDFs.
 */
export function handleFileSelection(
  event: Event,
  fileNameSignal: WritableSignal<string | null>,
  fileErrorSignal: WritableSignal<string | null>,
  form: FormGroup,
  formControlName: string = 'appointmentOrderPath'
): void {
  const input = event.target as HTMLInputElement;
  if (input.files && input.files.length > 0) {
    const file = input.files[0];

    // Basic MIME type and file extension check
    if (file.type !== 'application/pdf' && !file.name.toLowerCase().endsWith('.pdf')) {
      fileErrorSignal.set('Only PDF files are allowed.');
      fileNameSignal.set(null);
      form.patchValue({ [formControlName]: '' });
      input.value = '';
      return;
    }

    // File size check: 2MB limit (2 * 1024 * 1024 bytes)
    const MAX_SIZE = 2 * 1024 * 1024;
    if (file.size > MAX_SIZE) {
      fileErrorSignal.set('File size exceeds the 2MB limit.');
      fileNameSignal.set(null);
      form.patchValue({ [formControlName]: '' });
      input.value = '';
      return;
    }

    // Deep check: Verify file signature (magic bytes)
    const reader = new FileReader();
    reader.onload = (e: ProgressEvent<FileReader>) => {
      const arr = new Uint8Array(e.target?.result as ArrayBuffer);
      // Verify "%PDF" header signature: 25 50 44 46
      if (arr.length < 4 || arr[0] !== 0x25 || arr[1] !== 0x50 || arr[2] !== 0x44 || arr[3] !== 0x46) {
        fileErrorSignal.set('Invalid PDF file format. The file content signature does not match a PDF.');
        fileNameSignal.set(null);
        form.patchValue({ [formControlName]: '' });
        input.value = '';
      } else {
        fileErrorSignal.set(null);
        fileNameSignal.set(file.name);
        // Simulate file upload path
        const simulatedPath = `/documents/appointment_orders/${file.name}`;
        form.patchValue({ [formControlName]: simulatedPath });
      }
    };

    reader.onerror = () => {
      fileErrorSignal.set('Error reading file. Please try again.');
      fileNameSignal.set(null);
      form.patchValue({ [formControlName]: '' });
      input.value = '';
    };

    // Read only the first 4 bytes of the file for maximum performance
    const slice = file.slice(0, 4);
    reader.readAsArrayBuffer(slice);
  }
}

/**
 * Utility function to handle real-time transliteration to Tamil on input.
 */
export function handleTamilInput(
  event: Event,
  http: HttpClient,
  form: FormGroup,
  formControlName: string = 'employeeNameTamil'
): void {
  const input = event.target as HTMLInputElement;
  const value = input.value;
  if (/[a-zA-Z]/.test(value)) {
    const url = `https://inputtools.google.com/request?text=${encodeURIComponent(value)}&itc=ta-t-i0-und&num=1`;
    http.get<any>(url).subscribe({
      next: (res: any) => {
        if (res && res[0] === 'SUCCESS' && res[1]?.[0]?.[1]?.[0]) {
          const tamilText = res[1][0][1][0];
          const start = input.selectionStart;
          form.patchValue({ [formControlName]: tamilText }, { emitEvent: false });
          setTimeout(() => {
            input.setSelectionRange(start, start);
          }, 0);
        }
      }
    });
  }
}
