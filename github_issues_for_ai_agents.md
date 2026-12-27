# مُعلّم (Moallem) — GitHub Issues for AI Coding Agents

This document contains 10 structured, AI-agent-ready GitHub issues covering the full **مُعلّم (Moallem)** application—an RTL Arabic teacher management platform (dark mode default, light mode toggleable).

- **Stitch Source of Truth**: Project `Arabic Tutoring Management Dashboard` (`projects/5846856181462907705`), Design System `مُعلّم — Design System` (`assets/canvas_node_node_8398359104857818021`). See also [openspec/stitch-design-map.md](openspec/stitch-design-map.md).

Individual Markdown files for each issue are also saved in `docs/github-issues/` (`01-...md` through `10-...md`) so you can push them directly using `agy` or `gh` CLI after exporting the project ZIP (`Cmd/Ctrl+Shift+E` → **ZIP**).

---

## Dependency Order

1. **Issue #1**: Project Setup, RTL Shell & Design System (`DESIGN.md`, `tailwind.config.js`)
2. **Issue #2**: Splash, Onboarding & Auth Flow
3. **Issue #3**: Weekly Schedule Dashboard & Side Class List
4. **Issue #4**: Class States (Upcoming, Completed, Missed) & Attendance Tracking
5. **Issue #5**: Groups Directory & Group Details (Matching Home Schedule Logic)
6. **Issue #6**: Add / Edit Group Form (Optional Name, Friday Included, No Room/Max Capacity)
7. **Issue #7**: Students Directory & Add Student (Dynamic Group Filtering by Grade + QR)
8. **Issue #8**: Add Exceptional Class Form (Exceptional Only — No Scheduled/Makeup Here)
9. **Issue #9**: Payments & Financial Tracking
10. **Issue #10**: Statistics Dashboard & Settings (Dark/Light Theme Persistence)

---

## Issue 1: Project Setup, RTL Shell, and Dark-First Design System

- **Labels**: `setup`, `design-system`, `priority:high`
- **Reference Files**: `DESIGN.md`, `tailwind.config.js`, `components/*.html`
- **Stitch References**: `assets/canvas_node_node_8398359104857818021`, `projects/5846856181462907705/screens/node_11184677409735693312` (Desktop Shell), `projects/5846856181462907705/screens/node_17662694448777027267` (Mobile Shell)

### Context
Initialize the application shell with strict RTL Arabic layout (`lang="ar" dir="rtl"`), dark mode as the default (`class="dark"` on `<html>`), and `moallem_theme` localStorage persistence (`"light"` overrides default dark).

### Requirements
- Configure Tailwind with the exact color tokens from `tailwind.config.js`:
  - Light: `background: #F6F8FB`, `primary: #2563EB`, `on-surface: #0F172A`, `on-surface-variant: #475569`
  - Dark: `dark-background: #0B1120`, `dark-surface-container-lowest: #111827`, `dark-surface-container-low: #1E293B`, `dark-primary: #60A5FA`, `dark-on-primary: #0B1120`, `dark-on-surface: #F8FAFC`, `dark-on-surface-variant: #CBD5E1`, `dark-outline: #94A3B8`
  - Grade accents: `grade-one: #2563EB`, `grade-two: #16A34A`, `grade-three: #EA580C`
- Load Google Fonts: `Cairo` (600, 700) for headings (`font-headline`) and `IBM Plex Sans Arabic` (400, 500, 600) for body (`font-body`).
- Load `Material Symbols Outlined` for all icons.
- Build the responsive shared navigation shell:
  - **Desktop**: Top tab bar (`الجدول والحصص`, `المجموعات`, `الطلاب`, `المالية`, `الإحصائيات`), live class pill, teacher badge (`أ. كريم المنصور • رياضيات`).
  - **Mobile**: Fixed bottom navigation bar (`الرئيسية`, `المجموعات`, `الطلاب`, `المالية`) with `pb-24` content clearance.
- Ensure all `<select>` elements use `appearance-none` with a custom `expand_more` icon inside a `relative` wrapper.

### Acceptance Criteria
- [ ] App boots in RTL Arabic dark mode by default.
- [ ] Theme toggle persists `moallem_theme` in `localStorage` without flash on reload.
- [ ] All WCAG AA contrast ratios pass in both dark and light modes.
- [ ] Shared navigation routes cleanly across all top-level views on desktop and mobile.

---

## Issue 2: Splash, Onboarding, and Authentication Flow

- **Labels**: `feature`, `auth`, `onboarding`
- **Reference Screens**: `screens/splash-desktop/SplashDesktop.html`, `screens/splash-mobile/SplashMobile.html`, `screens/onboarding-desktop/OnboardingDesktop.html`, `screens/onboarding-mobile/OnboardingMobile.html`, `screens/auth-desktop/AuthDesktop.html`, `screens/auth-mobile/AuthMobile.html`
- **Stitch Screens**: Splash (`node_17756530793788192701`, `node_1629829199379776373`), Onboarding (`node_9212315435598553663`, `node_8027804090149025241`), Auth (`node_14716821935902650198`, `node_11024085970447022885`)

### Requirements
- **Splash Screen**: Brand mark (`مُعلّم`), tagline, and auto-redirect / CTA to onboarding or auth depending on first-run state.
- **Onboarding**: Multi-step RTL carousel/stepper highlighting schedule management, QR attendance, and financial tracking.
- **Auth**: Phone/email + password login and registration flow with validation, Arabic error states, and redirect to Weekly Schedule Dashboard.

### Acceptance Criteria
- [ ] First-time users see Splash → Onboarding → Auth.
- [ ] Returning authenticated users go directly to the Weekly Schedule Dashboard.
- [ ] Form validation messages display in clear Arabic with accessible error styling.

---

## Issue 3: Weekly Schedule Dashboard & Side Class List

- **Labels**: `feature`, `core`, `schedule`
- **Reference Screens**: `screens/schedule-desktop/ScheduleDesktop.html`, `screens/schedule-mobile/ScheduleMobile.html`
- **Stitch Screens**: Desktop (`node_11184677409735693312`), Mobile (`node_17662694448777027267`), Class States Legend (`node_1869052527989359342`)

### Requirements
- Display the interactive weekly/monthly calendar grid (Saturday–Friday, RTL).
- **Day Selection Behavior**: When a day is selected on the calendar, its classes are dynamically displayed in the side list (Desktop) / below-calendar list (Mobile) with the selected date header.
- **Filter Parity**: Grade filter chips (`الكل`, `الأول الثانوي`, `الثاني الثانوي`, `الثالث الثانوي`) and class status filters (`الكل`, `قادمة`, `مكتملة`, `فائتة / ملغاة`).
- Class cards show group name, grade color bar, time, student count, and status badge (`قادمة`, `جارية الآن`, `مكتملة`, `فائتة`, `ملغاة`, `استثنائية`).
- Clicking a class card navigates to the corresponding Class State / Attendance view.

### Acceptance Criteria
- [ ] Selecting any day updates the side class list immediately.
- [ ] Grade and status filters accurately filter the displayed classes.
- [ ] Empty state renders cleanly when a selected day has no classes.

---

## Issue 4: Class States (Upcoming, Completed, Missed) & Attendance Taking

- **Labels**: `feature`, `core`, `attendance`
- **Reference Screens**: `screens/class-states-desktop/ClassStatesDesktop.html`, `screens/class-coming-desktop/ClassComingDesktop.html`, `screens/class-coming-mobile/ClassComingMobile.html`, `screens/class-completed-desktop/ClassCompletedDesktop.html`, `screens/class-completed-mobile/ClassCompletedMobile.html`, `screens/class-missed-desktop/ClassMissedDesktop.html`, `screens/class-missed-mobile/ClassMissedMobile.html`, `screens/attendance-desktop/AttendanceDesktop.html`, `screens/attendance-mobile/AttendanceMobile.html`
- **Stitch Screens**: Upcoming (`node_7408447374093927122`, `node_2633532165102804767`), Completed (`node_201501862571614938`, `node_1463207044822322185`), Missed (`node_798244203024905655`, `node_9115591822974577066`), Attendance (`node_15715416595596969295`, `node_7995993850246942739`)

### Requirements
- **Upcoming (`قادمة`)**: Countdown/time info, option to start attendance, reschedule, or cancel.
- **Completed (`مكتملة`)**: Attendance summary (present/absent/late counts), lesson notes, and read-only/editable student roster.
- **Missed / Cancelled (`فائتة / ملغاة`)**: Reason display and **Create Makeup Class (`إنشاء حصة تعويضية`)** action—note: makeup classes are *only* created from a missed or cancelled class.
- **Attendance View**: Fast student check-in via QR scanner or manual toggle (`حاضر`, `غائب`, `متأخر`) with live counter updates.

### Acceptance Criteria
- [ ] Teachers can mark attendance via QR or manual toggle with instant state updates.
- [ ] Makeup class creation is triggered exclusively from missed/cancelled class screens.
- [ ] Completed classes lock or summarize attendance metrics accurately.

---

## Issue 5: Groups Directory & Group Details (Matching Home Schedule Logic)

- **Labels**: `feature`, `groups`
- **Reference Screens**: `screens/groups-desktop/GroupsDesktop.html`, `screens/groups-mobile/GroupsMobile.html`, `screens/group-details-desktop/GroupDetailsDesktop.html`, `screens/group-details-mobile/GroupDetailsMobile.html`
- **Stitch Screens**: Group Details (`node_2237690974781302882`, `node_2471626678803286545`)

### Requirements
- **Groups Directory**: List/grid of groups with grade filter chips matching the home schedule (`الكل`, `الأول الثانوي`, `الثاني الثانوي`, `الثالث الثانوي`), schedule summary, student count, and monthly fee.
- **Group Details**:
  - Apply the **exact same class scenario and filter logic** as the home Weekly Schedule (status filters: `الكل`, `قادمة`, `مكتملة`, `فائتة / ملغاة`, and interactive class state cards).
  - Tabs/sections for Group Schedule/Classes, Enrolled Students, and Group Financial Summary.

### Acceptance Criteria
- [ ] Group Details filters and class state scenarios match the home schedule 1:1.
- [ ] Grade filters on Groups Directory match the home schedule filter options.

---

## Issue 6: Add / Edit Group Form

- **Labels**: `feature`, `groups`, `forms`
- **Reference Screens**: `screens/add-group-desktop/AddGroupDesktop.html`, `screens/add-group-mobile/AddGroupMobile.html`
- **Stitch Screens**: Add Group (`node_3857531562202417758`, `node_14289134548234369334`)

### Requirements
- **Fields**:
  - **Group Name (`اسم المجموعة`)**: **Optional** (if left blank, auto-generate or label using grade + schedule).
  - **Grade (`الصف الدراسي`)**: `الأول الثانوي`, `الثاني الثانوي`, `الثالث الثانوي`.
  - **Days of the Week (`أيام الحصص`)**: Must include **Friday (`الجمعة`)** alongside Saturday–Thursday (`السبت`–`الخميس`).
  - **Class Time & Duration** and **Monthly Fee (`الاشتراك الشهري`)**.
- **Explicitly Excluded**:
  - **Do NOT** include a Room/Hall (`القاعة`) field.
  - **Do NOT** include a Max Capacity (`السعة القصوى`) field.

### Acceptance Criteria
- [ ] Form submits successfully even when Group Name is empty.
- [ ] Friday (`الجمعة`) is selectable in the days selector.
- [ ] No Room or Max Capacity inputs exist in UI or validation schema.

---

## Issue 7: Students Directory & Add Student (Dynamic Group Filtering + QR)

- **Labels**: `feature`, `students`, `forms`
- **Reference Screens**: `screens/students-desktop/StudentsDesktop.html`, `screens/students-mobile/StudentsMobile.html`, `screens/add-student-desktop/AddStudentDesktop.html`, `screens/add-student-mobile/AddStudentMobile.html`
- **Stitch Screens**: Students (`node_9921519253485080896`, `node_14175966396517215216`), Add Student (`node_15848773585855082264`, `node_1013731453468748591`)

### Requirements
- **Students Directory**: Searchable/filterable list by grade, group, and payment status; quick access to student QR code and payment status.
- **Add Student**:
  - Student name, phone, parent phone, and Grade (`الصف الدراسي`).
  - **Group Selection (`تحديد المجموعة`) during creation**: Dynamically filter available groups based on the selected Grade (`groupsByGrade`), showing schedule and monthly fee.
  - Live **Student QR Card Preview** updating in real time as name, grade, and group are entered.

### Acceptance Criteria
- [ ] Changing the Grade dropdown immediately filters the Group dropdown to matching groups.
- [ ] Live QR preview updates with student name, grade, group, and auto-calculated monthly fee.

---

## Issue 8: Add Exceptional Class Form

- **Labels**: `feature`, `schedule`, `forms`
- **Reference Screens**: `screens/add-class-desktop/AddClassDesktop.html`, `screens/add-class-mobile/AddClassMobile.html`
- **Stitch Screens**: Add Class (`node_14088473669578674327`, `node_4284095791524555163`)

### Requirements
- **Scope Rule**: Creating a class from this standalone form is **Exceptional Classes Only (`حصة استثنائية فقط`)**.
  - Regular/recurring classes are created **only** from the calendar/group schedule.
  - Makeup classes (`تعويضية`) are created **only** from a missed or cancelled class.
- **Fields**:
  - Grade (`الصف الدراسي`) & Group (`المجموعة`) selection.
  - Date, start time, duration, and optional note/topic.
  - Fixed badge/indicator showing class type is `استثنائية` (no toggle for `مجدولة` or `تعويضية`).

### Acceptance Criteria
- [ ] No `مجدولة` (scheduled) or `تعويضية` (makeup) type options appear in Add Class.
- [ ] Created class appears on the selected date in the Weekly Schedule with an `استثنائية` badge.

---

## Issue 9: Payments & Financial Tracking

- **Labels**: `feature`, `payments`
- **Reference Screens**: `screens/payments-desktop/PaymentsDesktop.html`, `screens/payments-mobile/PaymentsMobile.html`
- **Stitch Screens**: Payments (`node_13280962568165345432`, `node_9873648514883342771`)

### Requirements
- Monthly revenue summary cards (collected, pending, overdue).
- Filter by month, grade, group, and payment status (`مدفوع`, `متأخر`, `معلق`).
- One-tap "Mark as Paid" (`تسجيل الدفع`) action with receipt/timestamp update.

### Acceptance Criteria
- [ ] Recording a payment updates both the student row and summary KPI totals immediately.
- [ ] Filters narrow the student payment list accurately.

---

## Issue 10: Statistics Dashboard & Settings

- **Labels**: `feature`, `analytics`, `settings`
- **Reference Screens**: `screens/statistics-desktop/StatisticsDesktop.html`, `screens/statistics-mobile/StatisticsMobile.html`, `screens/settings-desktop/SettingsDesktop.html`, `screens/settings-mobile/SettingsMobile.html`
- **Stitch Screens**: Statistics (`node_8445094955758067231`, `node_5672084680423228131`), Settings (`node_3779769781692359544`, `node_7047684218581894992`)

### Requirements
- **Statistics**: Attendance rate trends, revenue breakdown by grade/group, class completion vs. missed/cancelled metrics.
- **Settings**:
  - Teacher profile (`أ. كريم المنصور • رياضيات`).
  - **Appearance**: Dark Mode (default) / Light Mode toggle synced with `moallem_theme`.
  - Notification & QR attendance preferences.

### Acceptance Criteria
- [ ] Theme toggle in Settings immediately updates the entire app and persists across reloads.
- [ ] Charts and KPI cards render cleanly in both dark and light themes.
