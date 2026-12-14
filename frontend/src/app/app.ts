import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { environment } from '../environments/environment';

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
  userRole: string = localStorage.getItem('user_role') || 'ADMIN';
  authMode: 'login' | 'register' = 'login';

  loginEmail: string = '';
  loginPassword: string = '';
  regFullName: string = '';
  regRole: string = 'HR_RECRUITMENT';
  authError: string = '';
  isSubmitting: boolean = false;

  sidebarCollapsed: boolean = false;
  activeTab: string = 'mis';
  toastMessage: string = '';

  misData: any = null;
  candidates: any[] = [];
  batches: any[] = [];
  trainings: any[] = [];
  assessments: any[] = [];
  auditLogs: any[] = [];

  searchQuery: string = '';
  stageFilter: string = 'ALL';

  selectedDossier: any = null;
  noteCategory: string = 'HR_REVIEW';
  noteContent: string = '';
  exceptionStage: string = 'ON_HOLD';
  exceptionReason: string = '';

  showRegisterModal: boolean = false;
  newCandidate = {
    fullName: '', email: '', contactNumber: '',
    hiringRole: 'Java Full Stack Engineer',
    technologyCategory: 'Java & Spring Boot',
    hiringBatch: 'Q1-2026-Wave-1',
    remarks: ''
  };

  newBatch = {
    batchName: '', technology: 'Java & Spring Boot',
    trainer: '', expectedEndDate: '', batchStatus: 'ACTIVE'
  };

  assignBatchForm = { candidateId: 0, batchId: 0 };
  trainingUpdateForm = { trainingId: 0, attendancePercentage: 90, completionPercentage: 100, status: 'COMPLETED', trainerRemarks: '' };

  scheduleAssessmentForm = { candidateId: 0, assessmentType: 'Core Technical Gate', maxScore: 100, passPercentage: 70 };
  evaluateAssessmentForm = { assessmentId: 0, score: 82, maxScore: 100, passPercentage: 70, remarks: '' };

  readinessForm = { candidateId: 0, documentationVerified: true, operationalApproved: true };
  deployForm = { candidateId: 0, allocatedProject: '', businessUnit: 'BFSI Digital' };

  roleOptions = ['Java Full Stack Engineer', 'Cloud & DevOps Engineer', 'Angular Frontend Developer', 'QA Automation Engineer', 'Data & AI Analyst', 'PMO Operations Analyst'];
  techOptions = ['Java & Spring Boot', 'Angular & TypeScript', 'Cloud & AWS', 'Microservices & Docker', 'Python & Data Engineering', 'Automation Testing'];
  recruitmentStatuses = ['REGISTERED', 'SCREENING', 'INTERVIEW_SCHEDULED', 'SELECTED', 'OFFER_PENDING', 'OFFER_ACCEPTED', 'REJECTED', 'WITHDRAWN'];
  allRoles = ['ADMIN', 'HR_RECRUITMENT', 'TRAINING_COORDINATOR', 'ASSESSMENT_COORDINATOR', 'OPERATIONS', 'DEPLOYMENT_MANAGER', 'VIEWER'];

  aiSummary: string = '';
  isLoadingAi: boolean = false;
  projectRequirement: string = '';
  aiMatchResult: string = '';
  isMatchingAi: boolean = false;

  constructor(private http: HttpClient, private cdr: ChangeDetectorRef) {}

  ngOnInit(): void {
    if (this.token) {
      this.refreshAll();
    }
  }

  private headers(): { headers: HttpHeaders } {
    return { headers: new HttpHeaders({ Authorization: 'Bearer ' + this.token }) };
  }

  showToast(msg: string): void {
    this.toastMessage = msg;
    this.cdr.detectChanges();
    setTimeout(() => { this.toastMessage = ''; this.cdr.detectChanges(); }, 3400);
  }

  getInitials(name: string): string {
    if (!name) return 'U';
    return name.split(' ').map(p => p.charAt(0)).slice(0, 2).join('').toUpperCase();
  }

  get canManageHiring(): boolean { return ['ADMIN', 'HR_RECRUITMENT', 'OPERATIONS'].includes(this.userRole); }
  get canManageTraining(): boolean { return ['ADMIN', 'TRAINING_COORDINATOR', 'OPERATIONS'].includes(this.userRole); }
  get canManageAssessment(): boolean { return ['ADMIN', 'ASSESSMENT_COORDINATOR', 'OPERATIONS'].includes(this.userRole); }
  get canManageDeployment(): boolean { return ['ADMIN', 'OPERATIONS', 'DEPLOYMENT_MANAGER'].includes(this.userRole); }
  get isReadOnly(): boolean { return this.userRole === 'VIEWER'; }

  login(): void {
    this.isSubmitting = true;
    this.authError = '';
    this.cdr.detectChanges();
    this.http.post<any>(this.apiUrl + '/auth/login', { email: this.loginEmail, password: this.loginPassword }).subscribe({
      next: (res) => this.onAuthSuccess(res),
      error: (err) => {
        this.isSubmitting = false;
        this.authError = err.status === 0 ? 'Backend unreachable on port 8080.' : (err.error?.error || 'Invalid credentials');
        this.cdr.detectChanges();
      }
    });
  }

  register(): void {
    this.isSubmitting = true;
    this.authError = '';
    this.cdr.detectChanges();
    this.http.post<any>(this.apiUrl + '/auth/register', {
      fullName: this.regFullName, email: this.loginEmail, password: this.loginPassword, role: this.regRole
    }).subscribe({
      next: (res) => this.onAuthSuccess(res),
      error: (err) => {
        this.isSubmitting = false;
        this.authError = err.error?.error || 'Registration failed';
        this.cdr.detectChanges();
      }
    });
  }

  private onAuthSuccess(res: any): void {
    this.token = res.token;
    this.userName = res.name;
    this.userRole = res.role;
    localStorage.setItem('jwt_token', res.token);
    localStorage.setItem('user_name', res.name);
    localStorage.setItem('user_role', res.role);
    this.isSubmitting = false;
    this.refreshAll();
    this.showToast('Signed in as ' + res.name);
  }

  quickLogin(email: string, pass: string): void {
    this.loginEmail = email;
    this.loginPassword = pass;
    this.login();
  }

  logout(): void {
    this.token = null;
    this.selectedDossier = null;
    localStorage.clear();
    this.cdr.detectChanges();
  }
  refreshAll(): void {
    this.http.get<any>(this.apiUrl + '/ops/mis', this.headers()).subscribe({
      next: (d) => { this.misData = d; this.cdr.detectChanges(); },
      error: (e) => { if (e.status === 401 || e.status === 403) this.logout(); }
    });
    this.http.get<any[]>(this.apiUrl + '/ops/candidates', this.headers()).subscribe({
      next: (d) => { this.candidates = d; this.cdr.detectChanges(); }
    });
    this.http.get<any[]>(this.apiUrl + '/ops/batches', this.headers()).subscribe({
      next: (d) => { this.batches = d; this.cdr.detectChanges(); }
    });
    this.http.get<any[]>(this.apiUrl + '/ops/trainings', this.headers()).subscribe({
      next: (d) => { this.trainings = d; this.cdr.detectChanges(); }
    });
    this.http.get<any[]>(this.apiUrl + '/ops/assessments', this.headers()).subscribe({
      next: (d) => { this.assessments = d; this.cdr.detectChanges(); }
    });
    this.http.get<any[]>(this.apiUrl + '/ops/audit-logs', this.headers()).subscribe({
      next: (d) => { this.auditLogs = d; this.cdr.detectChanges(); }
    });
  }

  registerCandidate(): void {
    this.http.post(this.apiUrl + '/ops/candidates', this.newCandidate, this.headers()).subscribe({
      next: () => {
        this.showRegisterModal = false;
        this.newCandidate = {
          fullName: '', email: '', contactNumber: '', hiringRole: 'Java Full Stack Engineer',
          technologyCategory: 'Java & Spring Boot', hiringBatch: 'Q1-2026-Wave-1', remarks: ''
        };
        this.refreshAll();
        this.showToast('Candidate registered');
      },
      error: (err) => this.showToast(err.error?.error || 'Validation error')
    });
  }

  updateRecruitmentStatus(candidateId: number, status: string): void {
    this.http.put(this.apiUrl + '/ops/candidates/' + candidateId + '/recruitment',
      { status, reason: 'Updated by ' + this.userName }, this.headers()).subscribe({
      next: () => {
        this.refreshAll();
        if (this.selectedDossier?.candidate?.id === candidateId) this.openDossier(candidateId);
        this.showToast('Updated to ' + status);
      },
      error: (err) => this.showToast(err.error?.error || 'Transition blocked')
    });
  }

  createBatch(): void {
    this.http.post(this.apiUrl + '/ops/batches', this.newBatch, this.headers()).subscribe({
      next: () => {
        this.newBatch = { batchName: '', technology: 'Java & Spring Boot', trainer: '', expectedEndDate: '', batchStatus: 'ACTIVE' };
        this.refreshAll();
        this.showToast('Training batch created');
      },
      error: (err) => this.showToast(err.error?.error || 'Batch creation failed')
    });
  }

  assignCandidateToBatch(): void {
    if (!this.assignBatchForm.candidateId || !this.assignBatchForm.batchId) return;
    this.http.post(this.apiUrl + '/ops/candidates/' + this.assignBatchForm.candidateId + '/assign-batch/' + this.assignBatchForm.batchId,
      {}, this.headers()).subscribe({
      next: () => {
        this.refreshAll();
        this.showToast('Assigned to training batch');
      },
      error: (err) => this.showToast(err.error?.error || 'Candidate must be SELECTED first')
    });
  }

  updateTrainingRecord(): void {
    if (!this.trainingUpdateForm.trainingId) return;
    this.http.put(this.apiUrl + '/ops/trainings/' + this.trainingUpdateForm.trainingId,
      this.trainingUpdateForm, this.headers()).subscribe({
      next: () => {
        this.refreshAll();
        this.showToast('Training progress updated');
      },
      error: (err) => this.showToast(err.error?.error || 'Requires 100% completion & >=75% attendance')
    });
  }

  scheduleAssessment(): void {
    if (!this.scheduleAssessmentForm.candidateId) return;
    this.http.post(this.apiUrl + '/ops/assessments/schedule', this.scheduleAssessmentForm, this.headers()).subscribe({
      next: () => {
        this.refreshAll();
        this.showToast('Assessment scheduled');
      },
      error: (err) => this.showToast(err.error?.error || 'Candidate must complete training first')
    });
  }

  evaluateAssessment(): void {
    if (!this.evaluateAssessmentForm.assessmentId) return;
    this.http.put(this.apiUrl + '/ops/assessments/' + this.evaluateAssessmentForm.assessmentId + '/evaluate',
      this.evaluateAssessmentForm, this.headers()).subscribe({
      next: (res: any) => {
        this.refreshAll();
        this.showToast('Evaluated: ' + res.resultStatus);
      },
      error: (err) => this.showToast(err.error?.error || 'Invalid score')
    });
  }

  verifyReadiness(): void {
    if (!this.readinessForm.candidateId) return;
    this.http.put(this.apiUrl + '/ops/candidates/' + this.readinessForm.candidateId + '/readiness',
      this.readinessForm, this.headers()).subscribe({
      next: () => {
        this.refreshAll();
        this.showToast('Readiness verified');
      },
      error: (err) => this.showToast(err.error?.error || 'Candidate must pass assessment first')
    });
  }

  executeDeployment(): void {
    if (!this.deployForm.candidateId) return;
    this.http.post(this.apiUrl + '/ops/candidates/' + this.deployForm.candidateId + '/deploy',
      this.deployForm, this.headers()).subscribe({
      next: () => {
        this.refreshAll();
        this.showToast('Candidate deployed');
      },
      error: (err) => this.showToast(err.error?.error || 'Verify readiness & enter project first')
    });
  }

  openDossier(candidateId: number): void {
    this.http.get<any>(this.apiUrl + '/ops/candidates/' + candidateId + '/dossier', this.headers()).subscribe({
      next: (d) => { this.selectedDossier = d; this.cdr.detectChanges(); }
    });
  }

  postNote(): void {
    if (!this.selectedDossier?.candidate?.id || !this.noteContent.trim()) return;
    this.http.post(this.apiUrl + '/ops/candidates/' + this.selectedDossier.candidate.id + '/notes',
      { category: this.noteCategory, content: this.noteContent }, this.headers()).subscribe({
      next: () => {
        this.noteContent = '';
        this.openDossier(this.selectedDossier.candidate.id);
        this.refreshAll();
        this.showToast('Note added');
      }
    });
  }

  applyException(): void {
    if (!this.selectedDossier?.candidate?.id || !this.exceptionReason.trim()) {
      this.showToast('Reason is mandatory');
      return;
    }
    this.http.put(this.apiUrl + '/ops/candidates/' + this.selectedDossier.candidate.id + '/exception',
      { stage: this.exceptionStage, reason: this.exceptionReason }, this.headers()).subscribe({
      next: () => {
        this.exceptionReason = '';
        this.openDossier(this.selectedDossier.candidate.id);
        this.refreshAll();
        this.showToast('Updated to ' + this.exceptionStage);
      },
      error: (err) => this.showToast(err.error?.error || 'Update failed')
    });
  }

  generateAiBriefing(): void {
    this.isLoadingAi = true;
    this.cdr.detectChanges();
    this.http.get<{ summary: string }>(this.apiUrl + '/reports/summary', this.headers()).subscribe({
      next: (r) => { this.aiSummary = r.summary; this.isLoadingAi = false; this.cdr.detectChanges(); },
      error: () => { this.aiSummary = 'AI Briefing unavailable.'; this.isLoadingAi = false; this.cdr.detectChanges(); }
    });
  }

  runAiMatcher(): void {
    if (!this.projectRequirement.trim()) return;
    this.isMatchingAi = true;
    this.cdr.detectChanges();
    this.http.post<{ matches: string }>(this.apiUrl + '/reports/match-job',
      { jobDescription: this.projectRequirement }, this.headers()).subscribe({
      next: (r) => { this.aiMatchResult = r.matches; this.isMatchingAi = false; this.cdr.detectChanges(); },
      error: () => { this.aiMatchResult = 'AI Matcher unavailable.'; this.isMatchingAi = false; this.cdr.detectChanges(); }
    });
  }

  get filteredCandidates(): any[] {
    return this.candidates.filter(c => {
      const sOk = this.stageFilter === 'ALL' || c.lifecycleStage === this.stageFilter;
      const q = this.searchQuery.toLowerCase();
      const qOk = !q || c.fullName.toLowerCase().includes(q) || c.candidateCode?.toLowerCase().includes(q) ||
                  c.hiringRole.toLowerCase().includes(q) || c.technologyCategory.toLowerCase().includes(q);
      return sOk && qOk;
    });
  }

  objectKeys(obj: any): string[] {
    return obj ? Object.keys(obj) : [];
  }

    // Smart Dropdown Filters (Only show eligible candidates/records)
  get eligibleForBatchAssignment(): any[] {
    return this.candidates.filter(c =>
      ['SELECTED', 'OFFER_ACCEPTED'].includes(c.recruitmentStatus) &&
      c.trainingStatus === 'NOT_ASSIGNED'
    );
  }

  get activeTrainingsOnly(): any[] {
    return this.trainings.filter(t => t.status !== 'COMPLETED' && t.status !== 'DROPPED');
  }

  get eligibleForAssessment(): any[] {
    return this.candidates.filter(c =>
      c.trainingStatus === 'COMPLETED' &&
      ['NOT_SCHEDULED', 'RETAKE_REQUIRED'].includes(c.assessmentStatus)
    );
  }

  get pendingAssessmentsOnly(): any[] {
    return this.assessments.filter(a => a.resultStatus === 'SCHEDULED');
  }

}
