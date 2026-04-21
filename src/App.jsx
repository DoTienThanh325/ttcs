import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import AuthLayout from './components/AuthLayout/AuthLayout';
import Login from './components/Login/Login';
import Home from './components/Home/Home';
import EmployeesOnline from './components/EmployeesOnline/EmployeesOnline';
import HomeContent from './components/Home/HomeContent';
import Departments from './components/Departments/Departments';
import AddEmployee from './components/EmployeesOnline/AddEmployee';
import { Profile } from './components/Profile/Profile';
import { DependentList } from './components/Profile/DependentList';
import AddDependent from './components/Profile/AddDependents';
import { Insurances } from './components/Profile/Insurances';
import { ChangePassword } from './components/Profile/ChangePassword';
import NewsCreate from './components/Home/NewsCreate';
import Tasks from './components/Task/Task';
import TaskAssignees from './components/Task/TaskEmployees';
import CreateTask from './components/Task/CreateTask';
import LeaveManagement from './components/LeaveManagement/LeaveManagement';
import Payroll from './components/Payroll/Payroll';
import CreateDepartment from './components/Departments/CreateDepartment';
import CreateJob from './components/Departments/CreateJob';
import { EducationLevel } from './components/Profile/EducationLevel';
import CheckinManagement from './components/CheckinManagement/CheckinManagement';

const App = () => {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<AuthLayout />}>
          <Route index element={<Navigate to="/login" replace />} />
          <Route path="login" element={<Login />} />
        </Route>
        <Route path="/home" element={<Home />}>
          <Route path="news/create" element={<NewsCreate />} />
          <Route path="departments" element={<Departments />} />
          <Route path="departments/add" element={<CreateDepartment />} />
          <Route path="jobs/add" element={<CreateJob />} />
          <Route path="" element={<HomeContent />}></Route>
          <Route path="employees-online" element={<EmployeesOnline />} />
          <Route path="employees-online/add" element={<AddEmployee />} />
          <Route path="checkin-management" element={<CheckinManagement />} />
          <Route path="task" element={<Tasks />} />
          <Route path="task/create-task" element={<CreateTask />} />
          <Route path="task/created-by-me/:taskId" element={<TaskAssignees />} />
          <Route path="leave-management" element={<LeaveManagement />} />
          <Route path="payroll" element={<Payroll />} />
          <Route path="profile" element={<Profile />} />
          <Route path="profile/dependents" element={<DependentList />} />
          <Route path="profile/dependents/add" element={<AddDependent />} />
          <Route path="profile/insurances" element={<Insurances />} />
          <Route path="profile/change-password" element={<ChangePassword />} />
          <Route path="profile/education-level" element={<EducationLevel />} />
        </Route>
      </Routes>
    </Router>
  );
};

export default App;
