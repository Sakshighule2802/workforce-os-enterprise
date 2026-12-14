import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { environment } from '../environments/environment';

interface Candidate {
  id?: number;
  fullName: string;
  email: string;
  role: string;
  projectName: string;
  status: string;
  updatedDate?: string;
}

interface AuditLog {
  id: number;
  action: string;
  details: string;
  timestamp: string;
}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html'
})
export class App implements OnInit {
  private apiUrl = environment.apiUrl;

  token: string | null = localStorage.getItem('jwt_token');
  userName: string = localStorage.getItem('user_name') || 'User';
  userRole: string = localStorage.getItem('user_role') || 'PMO_ADMIN';
  authMode: 'login' | 'register' = 'login';

  loginEmail: string = '';
  loginPassword: string = '';
  regFullName: string = '';
  regRole: string = 'HIRING_MANAGER';
  authError: string = '';
  isSubmitting: boolean = false;

  activeTab: string = 'dashboard';
  showAddModal: boolean = false;
  selectedCandidate: Candidate | null = null;
  toastMessage: string = '';

  candidates: Candidate[] = [];
  auditLogs: AuditLog[] = [];
  searchQuery: string = '';
  statusFilter: string = 'ALL';

  aiSummary: string = '';
  isLoadingAi: boolean = false;
  jobDescription: string = 'Looking for a Senior Java Spring Boot & Microservices engineer with banking domain experience for an urgent core banking project.';
  aiMatchResult: string = '';
  isMatchingAi: boolean = false;

  newCandidate: Candidate = { fullName: '', email: '', role: '', projectName: '', status: 'INTERVIEW' };
  statuses: string[] = ['INTERVIEW', 'OFFER_SENT', 'BGV_PENDING', 'DEPLOYED'];

  constructor(private http: HttpClient, private cdr: ChangeDetectorRef) {}

  ngOnInit(): void {
    if (this.token) {
      this.refreshAllData();
    }
  }

  get canEdit(): boolean {
    return this.userRole === 'PMO_ADMIN' || this.userRole === 'HIRING_MANAGER';
  }

  getInitials(name: string): string {
    if (!name) return 'U';
    return name.split(' ').map(part => part.charAt(0)).slice(0, 2).join('').toUpperCase();
  }

  showToast(msg: string): void {
    this.toastMessage = msg;
    this.cdr.detectChanges();
    setTimeout(() => {
      this.toastMessage = '';
      this.cdr.detectChanges();
    }, 3200);
  }

  private getAuthHeaders(): { headers: HttpHeaders } {
    return { headers: new HttpHeaders({ Authorization: `Bearer ${this.token}` }) };
  }

  login(): void {
    this.isSubmitting = true;
    this.authError = '';
    this.http.post<any>(`${this.apiUrl}/auth/login`, {
      email: this.loginEmail,
      password: this.loginPassword
    }).subscribe({
      next: (res) => this.handleAuthSuccess(res),
      error: (err) => {
        this.isSubmitting = false;
        this.authError = err.status === 0
          ? 'Cloud server is waking up... wait 15 seconds and click again.'
          : (err.error?.error || 'Invalid email or password.');
        this.cdr.detectChanges();
      }
    });
  }

  register(): void {
    this.isSubmitting = true;
    this.authError = '';
    this.http.post<any>(`${this.apiUrl}/auth/register`, {
      fullName: this.regFullName,
      email: this.loginEmail,
      password: this.loginPassword,
      role: this.regRole
    }).subscribe({
      next: (res) => this.handleAuthSuccess(res),
      error: (err) => {
        this.isSubmitting = false;
        this.authError = err.error?.error || 'Registration failed.';
        this.cdr.detectChanges();
      }
    });
  }

  private handleAuthSuccess(res: any): void {
    this.token = res.token;
    this.userName = res.name;
    this.userRole = res.role;
    localStorage.setItem('jwt_token', res.token);
    localStorage.setItem('user_name', res.name);
    localStorage.setItem('user_role', res.role);
    this.isSubmitting = false;
    this.refreshAllData();
    this.showToast(`Welcome back, ${res.name}`);
  }

  quickRoleLogin(role: 'ADMIN' | 'VIEWER'): void {
    this.authMode = 'login';
    this.loginEmail = role === 'ADMIN' ? 'admin@workforce.ai' : 'viewer@workforce.ai';
    this.loginPassword = role === 'ADMIN' ? 'admin123' : 'viewer123';
    this.login();
  }

  logout(): void {
    this.token = null;
    this.selectedCandidate = null;
    localStorage.clear();
    this.cdr.detectChanges();
  }

  refreshAllData(): void {
    this.loadCandidates();
    this.loadAuditLogs();
  }

  loadCandidates(): void {
    this.http.get<Candidate[]>(`${this.apiUrl}/candidates`, this.getAuthHeaders()).subscribe({
      next: (data) => {
        this.candidates = data;
        if (this.selectedCandidate) {
          this.selectedCandidate = data.find(c => c.id === this.selectedCandidate?.id) || null;
        }
        this.cdr.detectChanges();
      },
      error: (err) => { if (err.status === 401 || err.status === 403) this.logout(); }
    });
  }

  loadAuditLogs(): void {
    this.http.get<AuditLog[]>(`${this.apiUrl}/candidates/audit-logs`, this.getAuthHeaders()).subscribe({
      next: (logs) => { this.auditLogs = logs; this.cdr.detectChanges(); }
    });
  }

  seedDemoData(): void {
    this.http.post<Candidate[]>(`${this.apiUrl}/candidates/seed-demo`, {}, this.getAuthHeaders()).subscribe({
      next: () => {
        this.refreshAllData();
        this.showToast('Populated 8 enterprise resource records');
      }
    });
  }

  addCandidate(): void {
    if (!this.newCandidate.fullName || !this.newCandidate.role) return;
    this.http.post<Candidate>(`${this.apiUrl}/candidates`, this.newCandidate, this.getAuthHeaders()).subscribe({
      next: (saved) => {
        this.newCandidate = { fullName: '', email: '', role: '', projectName: '', status: 'INTERVIEW' };
        this.showAddModal = false;
        this.refreshAllData();
        this.showToast(`Onboarded ${saved.fullName} to pipeline`);
      }
    });
  }

  changeStatusDirect(id: number | undefined, status: string): void {
    if (!id) return;
    this.http.put(`${this.apiUrl}/candidates/${id}/status?status=${status}`, {}, this.getAuthHeaders()).subscribe({
      next: () => {
        this.refreshAllData();
        this.showToast(`Stage updated to ${status}`);
      }
    });
  }

  deleteCandidate(id: number | undefined): void {
    if (!id) return;
    this.http.delete(`${this.apiUrl}/candidates/${id}`, this.getAuthHeaders()).subscribe({
      next: () => {
        this.selectedCandidate = null;
        this.refreshAllData();
        this.showToast('Resource removed from pipeline');
      }
    });
  }

  generateAiReport(): void {
    this.isLoadingAi = true;
    this.cdr.detectChanges();
    this.http.get<{ summary: string }>(`${this.apiUrl}/reports/summary`, this.getAuthHeaders()).subscribe({
      next: (res) => { this.aiSummary = res.summary; this.isLoadingAi = false; this.cdr.detectChanges(); },
      error: () => { this.aiSummary = 'AI service temporarily unavailable.'; this.isLoadingAi = false; this.cdr.detectChanges(); }
    });
  }

  runAiJobMatcher(): void {
    if (!this.jobDescription.trim()) return;
    this.isMatchingAi = true;
    this.cdr.detectChanges();
    this.http.post<{ matches: string }>(`${this.apiUrl}/reports/match-job`,
      { jobDescription: this.jobDescription }, this.getAuthHeaders()).subscribe({
      next: (res) => { this.aiMatchResult = res.matches; this.isMatchingAi = false; this.cdr.detectChanges(); },
      error: () => { this.aiMatchResult = 'AI Matcher temporarily unavailable.'; this.isMatchingAi = false; this.cdr.detectChanges(); }
    });
  }

  get filteredCandidates(): Candidate[] {
    return this.candidates.filter(c => {
      const matchesStatus = this.statusFilter === 'ALL' || c.status === this.statusFilter;
      const q = this.searchQuery.toLowerCase();
      const matchesSearch = !q || c.fullName.toLowerCase().includes(q) ||
                            c.role.toLowerCase().includes(q) || c.projectName.toLowerCase().includes(q);
      return matchesStatus && matchesSearch;
    });
  }

  getByStatus(status: string): Candidate[] {
    return this.candidates.filter(c => c.status === status);
  }

  getPercentage(status: string): number {
    if (this.candidates.length === 0) return 0;
    return Math.round((this.getByStatus(status).length / this.candidates.length) * 100);
  }

  getBarColor(status: string): string {
    if (status === 'DEPLOYED') return '#059669';
    if (status === 'BGV_PENDING') return '#d97706';
    if (status === 'OFFER_SENT') return '#0284c7';
    return '#4f46e5';
  }

  exportCsv(): void {
    const headers = ['ID,Full Name,Email,Role,Project,Status,Last Updated'];
    const rows = this.filteredCandidates.map(c =>
      `${c.id},"${c.fullName}","${c.email}","${c.role}","${c.projectName}",${c.status},${c.updatedDate}`
    );
    const blob = new Blob([headers.concat(rows).join('\n')], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `WorkforceOS_Report_${new Date().toISOString().slice(0,10)}.csv`;
    a.click();
    this.showToast('CSV report downloaded');
  }
}
