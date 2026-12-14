import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

interface Candidate {
  id: number;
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
  updatedDate: string;
}

interface CandidateNote {
  id: number;
  candidateId: number;
  author: string;
  noteType: string;
  content: string;
  createdAt: string;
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

  token: string | null = null;

  userName = 'Sakshi Ghule (PMO Lead)';
  userRole = 'PMO_ADMIN';

  authMode: 'login' | 'register' = 'login';

  loginEmail = '';
  loginPassword = '';

  regFullName = '';
  regRole = 'HIRING_MANAGER';

  authError = '';
  isSubmitting = false;

  activeTab = 'dashboard';

  showWizardModal = false;
  isEditMode = false;
  wizardStep = 1;

  selectedCandidate: Candidate | null = null;

  candidateNotes: CandidateNote[] = [];
  newNoteContent = '';
  newNoteType = 'HR_REVIEW';

  toastMessage = '';

  candidates: Candidate[] = [];
  allNotes: CandidateNote[] = [];
  auditLogs: AuditLog[] = [];

  searchQuery = '';
  statusFilter = 'ALL';

  aiSummary = '';
  isLoadingAi = false;

  jobDescription =
    'Looking for a Senior Java Spring Boot & Microservices engineer with banking domain experience for an urgent core banking modernization project.';

  aiMatchResult = '';
  isMatchingAi = false;

  formModel: Candidate = this.createEmptyCandidate();

  statuses: string[] = [
    'INTERVIEW',
    'OFFER_SENT',
    'BGV_PENDING',
    'DEPLOYED'
  ];

  seniorityTiers: string[] = [
    'HR_PARTNER',
    'MANAGER',
    'TEAM_LEAD',
    'SENIOR',
    'JUNIOR'
  ];

  ngOnInit(): void {
    this.token = localStorage.getItem('wos_token');
    this.userName =
      localStorage.getItem('wos_user') ||
      'Sakshi Ghule (PMO Lead)';

    this.userRole =
      localStorage.getItem('wos_role') ||
      'PMO_ADMIN';

    this.loadFromStorage();
  }

  private loadFromStorage(): void {
    const saved = localStorage.getItem('wos_candidates');

    if (saved) {
      try {
        this.candidates = JSON.parse(saved);

        this.allNotes = JSON.parse(
          localStorage.getItem('wos_notes') || '[]'
        );

        this.auditLogs = JSON.parse(
          localStorage.getItem('wos_logs') || '[]'
        );
      } catch {
        this.initializeEnterpriseWorkspace();
      }
    } else {
      this.initializeEnterpriseWorkspace();
    }
  }

  private saveToStorage(): void {
    localStorage.setItem(
      'wos_candidates',
      JSON.stringify(this.candidates)
    );

    localStorage.setItem(
      'wos_notes',
      JSON.stringify(this.allNotes)
    );

    localStorage.setItem(
      'wos_logs',
      JSON.stringify(this.auditLogs)
    );
  }

  private addAudit(action: string, details: string): void {
    this.auditLogs.unshift({
      id: Date.now(),
      action,
      details,
      timestamp: new Date().toISOString()
    });
  }

  private initializeEnterpriseWorkspace(): void {
    const today = new Date().toISOString().slice(0, 10);

    this.candidates = [
      {
        id: 101,
        fullName: 'Ananya Iyer',
        email: 'ananya.iyer@workforceos.io',
        role: 'Director of People Operations',
        department: 'Human Resources',
        projectName: 'Global Workforce Governance',
        status: 'DEPLOYED',
        seniorityLevel: 'HR_PARTNER',
        reportingManager: 'VP Human Resources',
        experienceYears: 11.5,
        currentCtc: '28.0 LPA',
        expectedCtc: '32.0 LPA',
        previousCompany: 'Accenture',
        previousRole: 'HR Business Partner',
        skills: 'Talent Strategy, Workforce Planning, Compliance, Stakeholder Management',
        certifications: 'SHRM-SCP, PMP Certified',
        achievements: 'Reduced enterprise onboarding cycle time from 21 days to 6 days across 400+ hires.',
        onboardingProgress: 100,
        updatedDate: today
      },
      {
        id: 102,
        fullName: 'Vikramaditya Deshmukh',
        email: 'vikram.d@workforceos.io',
        role: 'Delivery & Engineering Manager',
        department: 'Engineering',
        projectName: 'HSBC Core Banking Modernization',
        status: 'DEPLOYED',
        seniorityLevel: 'MANAGER',
        reportingManager: 'Ananya Iyer',
        experienceYears: 9.0,
        currentCtc: '26.5 LPA',
        expectedCtc: '30.0 LPA',
        previousCompany: 'Capgemini',
        previousRole: 'Senior Technical Manager',
        skills: 'Java, Microservices Architecture, Agile Delivery, AWS, PMO Governance',
        certifications: 'AWS Solutions Architect Professional, Certified ScrumMaster',
        achievements: 'Delivered zero-downtime payment gateway migration for Tier-1 European banking client.',
        onboardingProgress: 100,
        updatedDate: today
      },
      {
        id: 103,
        fullName: 'Rohan Kulkarni',
        email: 'rohan.k@workforceos.io',
        role: 'Full Stack Technical Lead',
        department: 'Engineering',
        projectName: 'HSBC Core Banking Modernization',
        status: 'DEPLOYED',
        seniorityLevel: 'TEAM_LEAD',
        reportingManager: 'Vikramaditya Deshmukh',
        experienceYears: 6.5,
        currentCtc: '19.0 LPA',
        expectedCtc: '23.0 LPA',
        previousCompany: 'Infosys',
        previousRole: 'Technology Lead',
        skills: 'Java 17, Spring Boot, Angular, PostgreSQL, Docker, Kafka',
        certifications: 'Oracle Certified Java SE 17 Developer, AWS Developer Associate',
        achievements: 'Cut microservice API p99 latency by 42% and mentored a squad of 8 engineers.',
        onboardingProgress: 100,
        updatedDate: today
      },
      {
        id: 104,
        fullName: 'Meera Krishnan',
        email: 'meera.k@workforceos.io',
        role: 'Senior Backend Engineer',
        department: 'Cloud & DevOps',
        projectName: 'Barclays Cloud Migration',
        status: 'BGV_PENDING',
        seniorityLevel: 'SENIOR',
        reportingManager: 'Rohan Kulkarni',
        experienceYears: 4.5,
        currentCtc: '14.5 LPA',
        expectedCtc: '18.0 LPA',
        previousCompany: 'TCS',
        previousRole: 'Systems Engineer',
        skills: 'Java, Spring Security, Kubernetes, Terraform, PostgreSQL',
        certifications: 'Certified Kubernetes Application Developer (CKAD)',
        achievements: 'Automated CI/CD pipelines reducing release rollback incidents by 65%.',
        onboardingProgress: 75,
        updatedDate: today
      },
      {
        id: 105,
        fullName: 'Siddharth Nair',
        email: 'siddharth.n@workforceos.io',
        role: 'Senior Frontend Architect',
        department: 'Engineering',
        projectName: 'HSBC Core Banking Modernization',
        status: 'OFFER_SENT',
        seniorityLevel: 'SENIOR',
        reportingManager: 'Rohan Kulkarni',
        experienceYears: 5.0,
        currentCtc: '15.0 LPA',
        expectedCtc: '19.5 LPA',
        previousCompany: 'Cognizant',
        previousRole: 'Senior UI Associate',
        skills: 'Angular, TypeScript, RxJS, Design Systems, REST APIs',
        certifications: 'Google UX Design Certificate',
        achievements: 'Built reusable enterprise component library adopted across 12 internal banking portals.',
        onboardingProgress: 50,
        updatedDate: today
      },
      {
        id: 106,
        fullName: 'Priya Sharma',
        email: 'priya.s@workforceos.io',
        role: 'Junior Java Full Stack Developer',
        department: 'Engineering',
        projectName: 'Barclays Cloud Migration',
        status: 'INTERVIEW',
        seniorityLevel: 'JUNIOR',
        reportingManager: 'Rohan Kulkarni',
        experienceYears: 2.0,
        currentCtc: '6.8 LPA',
        expectedCtc: '9.5 LPA',
        previousCompany: 'Wipro',
        previousRole: 'Project Engineer',
        skills: 'Java, Spring Boot, Angular, SQL, Git, JUnit',
        certifications: 'Microsoft Azure Fundamentals (AZ-900)',
        achievements: 'Achieved 92% unit test coverage across core transaction modules.',
        onboardingProgress: 25,
        updatedDate: today
      }
    ];

    this.allNotes = [
      {
        id: 1,
        candidateId: 104,
        author: 'Ananya Iyer (HR)',
        noteType: 'BGV_UPDATE',
        content: 'Previous employment verification with TCS completed. Criminal & address check in final vendor queue.',
        createdAt: new Date().toISOString()
      },
      {
        id: 2,
        candidateId: 103,
        author: 'Vikramaditya Deshmukh',
        noteType: 'PERFORMANCE',
        content: 'Client technical panel rated system design 5/5. Approved for immediate production deployment.',
        createdAt: new Date().toISOString()
      }
    ];

    this.auditLogs = [
      {
        id: 1,
        action: 'SYSTEM_READY',
        details: 'Initialized WorkforceOS Enterprise Cloud Workspace',
        timestamp: new Date().toISOString()
      },
      {
        id: 2,
        action: 'STAGE_CHANGED',
        details: 'Meera Krishnan moved to BGV_PENDING (75% readiness)',
        timestamp: new Date().toISOString()
      },
      {
        id: 3,
        action: 'RESOURCE_DEPLOYED',
        details: 'Rohan Kulkarni deployed to HSBC Core Banking Modernization',
        timestamp: new Date().toISOString()
      }
    ];

    this.saveToStorage();
  }

  createEmptyCandidate(): Candidate {
    return {
      id: 0,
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
      onboardingProgress: 25,
      updatedDate: new Date().toISOString().slice(0, 10)
    };
  }

  get canEdit(): boolean {
    return (
      this.userRole === 'PMO_ADMIN' ||
      this.userRole === 'HIRING_MANAGER'
    );
  }

  getInitials(name: string): string {
    if (!name) return 'U';

    return name
      .split(' ')
      .map(p => p.charAt(0))
      .slice(0, 2)
      .join('')
      .toUpperCase();
  }

  splitTags(text: string): string[] {
    if (!text) return [];

    return text
      .split(',')
      .map(t => t.trim())
      .filter(t => t.length > 0);
  }

  showToast(msg: string): void {
    this.toastMessage = msg;

    setTimeout(() => {
      this.toastMessage = '';
    }, 3000);
  }

  login(): void {
    if (!this.loginEmail) {
      this.authError = 'Please enter your work email.';
      return;
    }

    this.authError = '';

    this.token = 'jwt-session-' + Date.now();

    this.userName = this.loginEmail
      .split('@')[0]
      .toUpperCase();

    this.userRole = this.loginEmail.includes('viewer')
      ? 'VIEWER'
      : 'PMO_ADMIN';

    localStorage.setItem('wos_token', this.token);
    localStorage.setItem('wos_user', this.userName);
    localStorage.setItem('wos_role', this.userRole);

    this.showToast('Signed in to WorkforceOS');
  }

  register(): void {
    if (!this.regFullName || !this.loginEmail) {
      this.authError = 'Please complete all required fields.';
      return;
    }

    this.authError = '';

    this.token = 'jwt-session-' + Date.now();
    this.userName = this.regFullName;
    this.userRole = this.regRole;

    localStorage.setItem('wos_token', this.token);
    localStorage.setItem('wos_user', this.userName);
    localStorage.setItem('wos_role', this.userRole);

    this.addAudit(
      'ACCOUNT_CREATED',
      'Provisioned workspace account for ' + this.userName
    );

    this.saveToStorage();

    this.showToast('Workspace account created');
  }

  quickRoleLogin(role: 'ADMIN' | 'VIEWER'): void {
    this.token = 'jwt-demo-' + Date.now();

    this.userName =
      role === 'ADMIN'
        ? 'Sakshi Ghule (PMO Lead)'
        : 'Client Executive (Read-Only)';

    this.userRole =
      role === 'ADMIN'
        ? 'PMO_ADMIN'
        : 'VIEWER';

    localStorage.setItem('wos_token', this.token);
    localStorage.setItem('wos_user', this.userName);
    localStorage.setItem('wos_role', this.userRole);

    this.showToast(
      'Launched ' +
      (role === 'ADMIN' ? 'Admin' : 'Read-Only') +
      ' Workspace'
    );
  }

  logout(): void {
    this.token = null;
    this.selectedCandidate = null;

    localStorage.removeItem('wos_token');
    localStorage.removeItem('wos_user');
    localStorage.removeItem('wos_role');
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
    if (!this.formModel.fullName || !this.formModel.role) {
      this.showToast('Please enter a name and role.');
      return;
    }

    this.formModel.updatedDate =
      new Date().toISOString().slice(0, 10);

    if (this.isEditMode) {
      const idx = this.candidates.findIndex(
        c => c.id === this.formModel.id
      );

      if (idx !== -1) {
        this.candidates[idx] = { ...this.formModel };

        this.selectedCandidate = this.candidates[idx];

        this.addAudit(
          'PROFILE_UPDATED',
          'Updated 360 dossier for ' + this.formModel.fullName
        );

        this.showToast(
          'Updated profile for ' + this.formModel.fullName
        );
      }
    } else {
      const newRecord: Candidate = {
        ...this.formModel,
        id: Date.now()
      };

      this.candidates.unshift(newRecord);

      this.addAudit(
        'RESOURCE_ONBOARDED',
        'Added ' + newRecord.fullName + ' (' + newRecord.role + ')'
      );

      this.showToast('Onboarded ' + newRecord.fullName);
    }

    this.showWizardModal = false;
    this.saveToStorage();
  }

  inspectCandidate(c: Candidate): void {
    this.selectedCandidate = c;

    this.candidateNotes = this.allNotes.filter(
      n => n.candidateId === c.id
    );
  }

  submitNote(): void {
    if (
      !this.selectedCandidate ||
      !this.newNoteContent.trim()
    ) {
      return;
    }

    const note: CandidateNote = {
      id: Date.now(),
      candidateId: this.selectedCandidate.id,
      author: this.userName,
      noteType: this.newNoteType,
      content: this.newNoteContent.trim(),
      createdAt: new Date().toISOString()
    };

    this.allNotes.unshift(note);

    this.candidateNotes = this.allNotes.filter(
      n => n.candidateId === this.selectedCandidate!.id
    );

    this.newNoteContent = '';

    this.addAudit(
      'REVIEW_NOTE_ADDED',
      'Logged ' + note.noteType +
      ' note for ' + this.selectedCandidate.fullName
    );

    this.saveToStorage();

    this.showToast('Review note added');
  }

  changeStatusDirect(id: number, status: string): void {
    const target = this.candidates.find(c => c.id === id);

    if (!target) return;

    const oldStatus = target.status;

    target.status = status;

    target.onboardingProgress =
      status === 'DEPLOYED'
        ? 100
        : status === 'BGV_PENDING'
        ? 75
        : status === 'OFFER_SENT'
        ? 50
        : 25;

    target.updatedDate =
      new Date().toISOString().slice(0, 10);

    this.addAudit(
      'STAGE_CHANGED',
      target.fullName + ': ' + oldStatus + ' -> ' + status
    );

    this.saveToStorage();

    this.showToast('Stage updated to ' + status);
  }

  deleteCandidate(id: number): void {
    const target = this.candidates.find(c => c.id === id);

    this.candidates = this.candidates.filter(
      c => c.id !== id
    );

    this.allNotes = this.allNotes.filter(
      n => n.candidateId !== id
    );

    this.selectedCandidate = null;
    this.candidateNotes = [];

    if (target) {
      this.addAudit(
        'RESOURCE_REMOVED',
        'Removed ' + target.fullName + ' from workspace'
      );
    }

    this.saveToStorage();

    this.showToast('Employee record removed');
  }

  generateAiReport(): void {
    this.isLoadingAi = true;

    setTimeout(() => {
      const total = this.candidates.length;
      const deployed = this.getByStatus('DEPLOYED').length;
      const bgv = this.getByStatus('BGV_PENDING');

      const rate =
        total > 0
          ? Math.round((deployed / total) * 100)
          : 0;

      this.aiSummary =
        'EXECUTIVE PMO & TALENT READINESS BRIEFING\n\n' +
        '• Deployment Velocity: ' +
        deployed + ' of ' + total +
        ' tracked resources (' + rate +
        '%) are currently deployed and billable.\n' +

        '• Compliance & BGV Bottlenecks: ' +
        bgv.length +
        ' resource(s) pending background verification' +

        (bgv.length > 0
          ? ' (' +
            bgv.map(b => b.fullName + ' - ' + b.projectName)
              .join(', ') +
            ').'
          : '.') +

        '\n• Organizational Health: Average workspace onboarding readiness stands at ' +
        this.averageProgress +
        '% across all active departments.\n' +

        '• Recommended Action: Prioritize vendor BGV clearance for senior cloud/backend engineers to unblock upcoming sprint commitments.';

      this.isLoadingAi = false;
    }, 650);
  }

  runAiJobMatcher(): void {
    if (!this.jobDescription.trim()) {
      this.showToast('Enter a job description first.');
      return;
    }

    this.isMatchingAi = true;

    setTimeout(() => {
      const jdWords = this.jobDescription
        .toLowerCase()
        .split(/\W+/)
        .filter(w => w.length > 2);

      const scored = this.candidates
        .map(c => {
          const profileText = (
            c.role + ' ' +
            c.skills + ' ' +
            c.certifications + ' ' +
            c.previousCompany
          ).toLowerCase();

          let hits = 0;

          jdWords.forEach(w => {
            if (profileText.includes(w)) {
              hits++;
            }
          });

          const score = Math.min(
            98,
            Math.max(
              64,
              62 +
              hits * 6 +
              Math.round((c.experienceYears || 2) * 2)
            )
          );

          return {
            candidate: c,
            score
          };
        })
        .sort((a, b) => b.score - a.score)
        .slice(0, 3);

      this.aiMatchResult =
        'TOP AI-RANKED CANDIDATE MATCHES\n\n' +

        scored.map((item, i) =>
          (i + 1) + '. ' +
          item.candidate.fullName +
          ' — ' + item.score +
          '% Fit Score\n' +

          '   Role: ' +
          item.candidate.role +
          ' (' + item.candidate.experienceYears +
          ' yrs exp, Ex-' +
          (item.candidate.previousCompany || 'Enterprise') +
          ')\n' +

          '   Key Stack: ' +
          item.candidate.skills +
          ' | Current Stage: ' +
          item.candidate.status
        ).join('\n\n');

      this.isMatchingAi = false;
    }, 650);
  }

  get filteredCandidates(): Candidate[] {
    return this.candidates.filter(c => {
      const matchesStatus =
        this.statusFilter === 'ALL' ||
        c.status === this.statusFilter;

      const q = this.searchQuery.toLowerCase().trim();

      const matchesSearch =
        !q ||
        c.fullName.toLowerCase().includes(q) ||
        c.role.toLowerCase().includes(q) ||
        (c.projectName &&
          c.projectName.toLowerCase().includes(q)) ||
        (c.skills &&
          c.skills.toLowerCase().includes(q)) ||
        (c.previousCompany &&
          c.previousCompany.toLowerCase().includes(q));

      return matchesStatus && matchesSearch;
    });
  }

  getByStatus(status: string): Candidate[] {
    return this.candidates.filter(
      c => c.status === status
    );
  }

  getBySeniority(level: string): Candidate[] {
    return this.candidates.filter(
      c => (c.seniorityLevel || 'SENIOR') === level
    );
  }

  get averageProgress(): number {
    if (this.candidates.length === 0) return 0;

    const sum = this.candidates.reduce(
      (acc, c) => acc + (c.onboardingProgress || 0),
      0
    );

    return Math.round(sum / this.candidates.length);
  }

  getPercentage(status: string): number {
    if (this.candidates.length === 0) return 0;

    return Math.round(
      (this.getByStatus(status).length /
        this.candidates.length) * 100
    );
  }

  getBarColor(status: string): string {
    if (status === 'DEPLOYED') return '#059669';
    if (status === 'BGV_PENDING') return '#d97706';
    if (status === 'OFFER_SENT') return '#0284c7';

    return '#4f46e5';
  }

  exportCsv(): void {
    const headers = [
      'ID,Name,Email,Role,Department,Seniority,Manager,Exp(Yrs),CurrentCTC,ExpectedCTC,PrevCompany,Skills,Certifications,Status,Progress%'
    ];

    const rows = this.filteredCandidates.map(c =>
      c.id +
      ',"' + c.fullName + '"' +
      ',"' + c.email + '"' +
      ',"' + c.role + '"' +
      ',"' + c.department + '"' +
      ',"' + c.seniorityLevel + '"' +
      ',"' + c.reportingManager + '"' +
      ',' + c.experienceYears +
      ',"' + c.currentCtc + '"' +
      ',"' + c.expectedCtc + '"' +
      ',"' + c.previousCompany + '"' +
      ',"' + c.skills + '"' +
      ',"' + c.certifications + '"' +
      ',' + c.status +
      ',' + c.onboardingProgress
    );

    const blob = new Blob(
      [headers.concat(rows).join('\n')],
      { type: 'text/csv;charset=utf-8;' }
    );

    const url = window.URL.createObjectURL(blob);

    const a = document.createElement('a');

    a.href = url;
    a.download = 'WorkforceOS_360_Report.csv';

    a.click();

    window.URL.revokeObjectURL(url);

    this.showToast('Full 360 CSV report downloaded');
  }
}