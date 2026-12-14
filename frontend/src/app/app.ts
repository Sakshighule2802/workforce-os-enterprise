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
  department: string;
  projectName: string;
  status: string;
  seniorityLevel: string;
  reportingManager: string;
  experienceYears: number;
  currentCtc: string;
  expectedCtc: string;
  previousCompany: string;
  previousRole: string;
  skills: string;
  certifications: string;
  achievements: string;
  onboardingProgress: number;
  updatedDate?: string;
}

interface CandidateNote {
  id?: number;
  candidateId?: number;
  author: string;
  noteType: string;
  content: string;
  createdAt?: string;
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
  showWizardModal: boolean = false;
  isEditMode: boolean = false;
  wizardStep: number = 1;

  selectedCandidate: Candidate | null = null;
  candidateNotes: CandidateNote[] = [];
  newNoteContent: string = '';
  newNoteType: string = 'HR_REVIEW';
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

  formModel: Candidate = this.createEmptyCandidate();
  statuses: string[] = ['INTERVIEW', 'OFFER_SENT', 'BGV_PENDING', 'DEPLOYED'];
  seniorityTiers: string[] = ['HR_PARTNER', 'MANAGER', 'TEAM_LEAD', 'SENIOR', 'JUNIOR'];

  constructor(private http: HttpClient, private cdr: ChangeDetectorRef) { }

  ngOnInit(): void {
    if (this.token) {
      this.refreshAllData();
    }
  }

  createEmptyCandidate(): Candidate {
    return {
      fullName: '',
      email: '',
      role: '',
      department: 'Engineering',
      projectName: '',
      status: 'INTERVIEW',
      seniorityLevel: 'SENIOR',
      reportingManager: '',
      experienceYears: 3,
      currentCtc: '',
      expectedCtc: '',
      previousCompany: '',
      previousRole: '',
      skills: '',
      certifications: '',
      achievements: '',
      onboardingProgress: 25
    };
  }

  get canEdit(): boolean {
    return this.userRole === 'PMO_ADMIN' || this.userRole === 'HIRING_MANAGER';
  }

  getInitials(name: string): string {
    if (!name) return 'U';
    return name.split(' ').map(p => p.charAt(0)).slice(0, 2).join('').toUpperCase();
  }

  splitTags(text: string): string[] {
    if (!text) return [];
    return text.split(',').map(t => t.trim()).filter(t => t.length > 0);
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

  openCreateWizard(): void {
    this.isEditMode = false;
    this.wizardStep = 1;
    this.formModel = this.createEmptyCandidate();
    this.showWizardModal = true;
  }

  openEditWizard(c: Candidate): void {
    this.isEditMode = true;
    this.wizardStep = 1;
    this.formModel = { ...c };
    this.showWizardModal = true;
  }

  saveResourceForm(): void {
    if (!this.formModel.fullName || !this.formModel.role) return;
    if (this.isEditMode && this.formModel.id) {
      this.http.put<Candidate>(`${this.apiUrl}/candidates/${this.formModel.id}`, this.formModel, this.getAuthHeaders()).subscribe({
        next: (saved) => {
          this.showWizardModal = false;
          this.refreshAllData();
          this.showToast(`Updated 360° profile for ${saved.fullName}`);
        }
      });
    } else {
      this.http.post<Candidate>(`${this.apiUrl}/candidates`, this.formModel, this.getAuthHeaders()).subscribe({
        next: (saved) => {
          this.showWizardModal = false;
          this.refreshAllData();
          this.showToast(`Onboarded ${saved.fullName} to workspace`);
        }
      });
    }
  }

  inspectCandidate(c: Candidate): void {
    this.selectedCandidate = c;
    this.candidateNotes = [];
    if (c.id) {
      this.http.get<CandidateNote[]>(`${this.apiUrl}/candidates/${c.id}/notes`, this.getAuthHeaders()).subscribe({
        next: (notes) => { this.candidateNotes = notes; this.cdr.detectChanges(); }
      });
    }
  }

  submitNote(): void {
    if (!this.selectedCandidate?.id || !this.newNoteContent.trim()) return;
    const payload: CandidateNote = {
      author: this.userName,
      noteType: this.newNoteType,
      content: this.newNoteContent
    };
    this.http.post<CandidateNote>(`${this.apiUrl}/candidates/${this.selectedCandidate.id}/notes`, payload, this.getAuthHeaders()).subscribe({
      next: () => {
        this.newNoteContent = '';
        if (this.selectedCandidate) this.inspectCandidate(this.selectedCandidate);
        this.loadAuditLogs();
        this.showToast('Review note logged');
      }
    });
  }

  changeStatusDirect(id: number | undefined, status: string): void {
    if (!id) return;
    this.http.put(`${this.apiUrl}/candidates/${id}/status?status=${status}`, {}, this.getAuthHeaders()).subscribe({
      next: () => {
        this.refreshAllData();
        this.showToast(`Pipeline stage updated to ${status}`);
      }
    });
  }

  deleteCandidate(id: number | undefined): void {
    if (!id) return;
    this.http.delete(`${this.apiUrl}/candidates/${id}`, this.getAuthHeaders()).subscribe({
      next: () => {
        this.selectedCandidate = null;
        this.refreshAllData();
        this.showToast('Resource removed from workspace');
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
        this.http.post<{ matches: string }>(this.apiUrl + '/reports/match-job',
      { jobDescription: this.jobDescription }, this.getAuthHeaders()).subscribe({
      next: (res) => { this.aiMatchResult = res.matches; this.isMatchingAi = false; this.cdr.detectChanges(); },
      error: () => { this.aiMatchResult = 'AI Matcher temporarily unavailable.'; this.isMatchingAi = false; this.cdr.detectChanges(); }
    });
  }

  get filteredCandidates(): Candidate[] {
    return this.candidates.filter(c => {
      const matchesStatus = this.statusFilter === 'ALL' || c.status === this.statusFilter;
      const q = this.searchQuery.toLowerCase();
      const matchesSearch = !q ||
        c.fullName.toLowerCase().includes(q) ||
        c.role.toLowerCase().includes(q) ||
        (c.projectName && c.projectName.toLowerCase().includes(q)) ||
        (c.skills && c.skills.toLowerCase().includes(q)) ||
        (c.previousCompany && c.previousCompany.toLowerCase().includes(q));
      return matchesStatus && matchesSearch;
    });
  }

  getByStatus(status: string): Candidate[] {
    return this.candidates.filter(c => c.status === status);
  }

  getBySeniority(level: string): Candidate[] {
    return this.candidates.filter(c => (c.seniorityLevel || 'SENIOR') === level);
  }

  get averageProgress(): number {
    if (this.candidates.length === 0) return 0;
    const sum = this.candidates.reduce((acc, c) => acc + (c.onboardingProgress || 0), 0);
    return Math.round(sum / this.candidates.length);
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
    const headers = ['ID,Name,Email,Role,Department,Seniority,Manager,Exp(Yrs),CurrentCTC,ExpectedCTC,PrevCompany,Skills,Certifications,Status,Progress%'];
    const rows = this.filteredCandidates.map(c =>
      c.id + ',"' + c.fullName + '","' + c.email + '","' + c.role + '","' + c.projectName + '",' + c.status + ',' + c.onboardingProgress
    );
    const blob = new Blob([headers.concat(rows).join('\n')], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'WorkforceOS_360_Report.csv';
    a.click();
    this.showToast('Full 360 CSV report downloaded');
  }
}
