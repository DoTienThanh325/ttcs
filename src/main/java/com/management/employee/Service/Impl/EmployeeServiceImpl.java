package com.management.employee.Service.Impl;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.management.employee.Converter.EmployeeConverter;
import com.management.employee.Entity.*;
import com.management.employee.Repository.*;
import com.management.employee.Service.EmployeeAccountService;
import com.management.employee.Service.EmployeeService;
import com.management.employee.Utils.DateFormatter;
import com.management.employee.Utils.NumberUtils;
import com.management.employee.model.EmployeeDTO;
import com.management.employee.model.EmployeeHomeAdminDTO;
import com.management.employee.model.EmployeeSignUpDTO;
import com.management.employee.model.EmployeeTaskAssigedDTO;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmployeeConverter employeeConverter;

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private EmployeeAccountService employeeAccountService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private InsuranceRepository insuranceRepository;

    @Autowired
    private TaskAssignmentRepository taskAssignmentRepository;

    private List<EmployeeHomeAdminDTO> convertToHomeAdminDTOList(List<EmployeeEntity> employeeEntities) {
        List<EmployeeHomeAdminDTO> employeeHomeAdminDTOs = new ArrayList<>();
        for (EmployeeEntity employeeEntity : employeeEntities) {
            EmployeeHomeAdminDTO employeeHomeAdminDTO = employeeConverter.convertToHomeAdminDTO(employeeEntity);
            employeeHomeAdminDTOs.add(employeeHomeAdminDTO);
        }
        return employeeHomeAdminDTOs;
    }

    @Override
    public List<EmployeeHomeAdminDTO> findAll() {
        List<EmployeeEntity> employeeEntities = employeeRepository.findAll();
        return convertToHomeAdminDTOList(employeeEntities);
    }

    @Override
    public List<EmployeeHomeAdminDTO> findByNameAndDepartment(String name, String department) {
        List<EmployeeEntity> employeeEntities = employeeRepository.findByNameAndDepartment(name, department);
        return convertToHomeAdminDTOList(employeeEntities);
    }

    @Override
    public List<EmployeeHomeAdminDTO> findByStatus(Integer employeeId) {
        List<EmployeeEntity> employeeEntities = employeeRepository.findByIdNotAndEmployeeAccount_Status(employeeId,
                "ONLINE");
        return convertToHomeAdminDTOList(employeeEntities);
    }

    @Override
    public List<EmployeeHomeAdminDTO> findByDepartment_Id(Integer departmentId) {
        List<EmployeeEntity> employeeEntities = employeeRepository.findByDepartment_Id(departmentId);
        return convertToHomeAdminDTOList(employeeEntities);
    }

    @Override
    public List<EmployeeHomeAdminDTO> findByJob_JobNameStartingWithIgnoreCaseAndJob_JobNameNotContaining(String jobName,
            String excludedJobName) {
        List<EmployeeEntity> employeeEntities = employeeRepository
                .findByJob_JobNameStartingWithIgnoreCaseAndJob_JobNameNotContaining(jobName, excludedJobName);
        return convertToHomeAdminDTOList(employeeEntities);
    }

    @Override
    public EmployeeDTO findById(Integer id) {
        EmployeeEntity employeeEntity = employeeRepository.findById(id).orElse(null);
        if (employeeEntity != null) {
            return employeeConverter.convertToDTO(employeeEntity);
        }
        return null;
    }

    @Override
    public void createEmployee(EmployeeSignUpDTO employeeSignUpDTO) throws Exception {
        DepartmentEntity departmentEntity = departmentRepository.findById(employeeSignUpDTO.getDepartmentId())
                .orElseThrow(
                        () -> new RuntimeException("Deparment not found with ID: " + employeeSignUpDTO
                                .getDepartmentId()));

        JobEntity jobEntity = jobRepository.findById(employeeSignUpDTO.getJobId()).orElseThrow(
                () -> new RuntimeException("Job not found with ID: " + employeeSignUpDTO.getJobId()));

        ContractEntity contractEntity = contractRepository.createEmployeeContract(employeeSignUpDTO);
        EmployeeAccountEntity employeeAccountEntity = employeeAccountService.createEmployeeAccount(employeeSignUpDTO);

        EmployeeEntity employeeEntity = EmployeeEntity.builder()
                .name(employeeSignUpDTO.getName())
                .birthday(DateFormatter.parseVietnamese(employeeSignUpDTO.getBirthday()))
                .gender(employeeSignUpDTO.getGender())
                .email(employeeSignUpDTO.getEmail())
                .phoneNumber(employeeSignUpDTO.getPhoneNumber())
                .address(employeeSignUpDTO.getAddress())
                .department(departmentEntity)
                .job(jobEntity)
                .contract(contractEntity)
                .employeeAccount(employeeAccountEntity)
                .build();

        contractEntity.setEmployee(employeeEntity);
        employeeAccountEntity.setEmployee(employeeEntity);

        employeeRepository.save(employeeEntity);
    }

    @Override
    public void updateInfo(Integer employeeId, EmployeeDTO employeeDTO) {
        EmployeeEntity employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + employeeId));

        employeeConverter.convertToEntity(employeeDTO, employee);
        employeeRepository.save(employee);
    }

    @Override
    public void addInsurance(Integer employeeId, Map<String, List<Integer>> request) {
        EmployeeEntity employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Can't find employee!"));
        if (request == null) {
            throw new RuntimeException("No Insurance add!");
        }
        List<InsuranceEntity> insurances = employee.getInsurances();

        for (Integer insuranceId : request.get("insuranceIds")) {
            InsuranceEntity insurance = insuranceRepository.findById(insuranceId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bảo hiểm với ID: " + insuranceId));
            if (insurances.contains(insurance)) {
                throw new RuntimeException("Employee already has insurance with ID: " + insuranceId);
            }
            insurance.getEmployees().add(employee);
            insuranceRepository.save(insurance);
            insurances.add(insurance);
        }
        employee.setInsurances(insurances);
        employeeRepository.save(employee);
    }

    @Override
    public EmployeeDTO viewProfile(Integer employeeId) {
        EmployeeEntity employee = employeeRepository.findById(employeeId).orElse(null);
        if (employee == null) {
            throw new RuntimeException("Employee not found with ID: " + employeeId);
        }
        return employeeConverter.convertToDTO(employee);
    }

    @Override
    public List<EmployeeHomeAdminDTO> findByDepartment(EmployeeAccountEntity employeeAccountEntity) {
        EmployeeEntity employee = employeeAccountEntity.getEmployee();
        String role = employeeAccountEntity.getRole();
        List<EmployeeEntity> employeeEntities = new ArrayList<>();
        if (role.equals("LEAD")) {
            employeeEntities = employeeRepository.findByDepartment_IdAndIdNot(employee.getDepartment().getId(),
                    employee.getId());
        }
        List<EmployeeHomeAdminDTO> employeeHomeAdminDTOs = employeeEntities.stream().map(employeeEntity -> {
            return employeeConverter.convertToHomeAdminDTO(employeeEntity);
        }).collect(Collectors.toList());

        return employeeHomeAdminDTOs;
    }

    @Override
    public void changeEmployeeInfo(Map<String, String> employeeInfo, Integer employeeId) {
        EmployeeEntity employeeEntity = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Can't find employee!"));

        for (String key : employeeInfo.keySet()) {
            if (key.equals("departmentId")) {
                Integer departmentId = NumberUtils.stringToInteger(employeeInfo.get(key));
                if (!departmentId.equals(employeeEntity.getDepartment().getId())) {
                    DepartmentEntity departmentEntity = departmentRepository.findById(departmentId).orElse(null);
                    employeeEntity.setDepartment(departmentEntity);

                    String departmentName = departmentEntity.getName().toLowerCase();
                    if (departmentName.equals("ban lãnh đạo")) {
                        employeeEntity.getEmployeeAccount().setRole("ADMIN");
                    } else if (departmentName.equals("ban giám đốc")) {
                        employeeEntity.getEmployeeAccount().setRole("MANAGER");
                    }
                }
            } else if (key.equals("jobId")) {
                Integer jobId = NumberUtils.stringToInteger(employeeInfo.get(key));
                if (!jobId.equals(employeeEntity.getJob().getId())) {
                    JobEntity jobEntity = jobRepository.findById(jobId).orElse(null);
                    employeeEntity.setJob(jobEntity);

                    String jobName = jobEntity.getJobName().toLowerCase();
                    if (jobName.contains("trưởng phòng")) {
                        employeeEntity.getEmployeeAccount().setRole("LEAD");
                    }
                }
            } else if (key.equals("basicSalary")) {
                Double basicSalary = NumberUtils.stringToDouble(employeeInfo.get(key));
                employeeEntity.getContract().setBasicSalary(basicSalary);
            } else if (key.equals("startDate")) {
                LocalDate starDate = DateFormatter.parseVietnamese(employeeInfo.get(key));
                employeeEntity.getContract().setStartDate(starDate);
            } else if (key.equals("endDate")) {
                LocalDate endDate = DateFormatter.parseVietnamese(employeeInfo.get(key));
                employeeEntity.getContract().setEndDate(endDate);
            }
        }

        employeeRepository.save(employeeEntity);
    }

    @Override
    public void deleteEmployee(Integer employeeId) {
        EmployeeEntity employeeEntity = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Can't find employee!"));
        employeeRepository.delete(employeeEntity);
    }

    @Override
    public List<EmployeeHomeAdminDTO> getAssignableEmployees(Integer employeeId) {
        EmployeeEntity employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Can't find employee!"));
        String role = employee.getEmployeeAccount().getRole();
        List<EmployeeEntity> result = new ArrayList<>();

        switch (role) {
            case "ADMIN":
                // Admin giao việc cho giám đốc bộ phận (role MANAGER)
                result.addAll(employeeRepository.findByEmployeeAccount_Role("MANAGER"));
                break;
            case "MANAGER":
                // Manager giao việc cho trưởng phòng (role LEAD) trong phòng ban của mình
                List<ManagerDepartmentEntity> managerDepartmentEntities = employee.getManagerDepartmentEntities();
                for (ManagerDepartmentEntity managerDepartmentEntity : managerDepartmentEntities) {
                    result.addAll(employeeRepository.findByDepartment_IdAndEmployeeAccount_Role(
                            managerDepartmentEntity.getDepartment().getId(), "LEAD"));
                }
                break;
            case "LEAD":
                // Lead giao việc cho nhân viên (role STAFF) trong phòng mình, trừ chính mình
                result.addAll(employeeRepository.findByDepartment_IdAndEmployeeAccount_Role(
                        employee.getDepartment().getId(), "STAFF"));
                break;
            default:
                result = new ArrayList<>();
        }

        return result.stream()
                .map(employeeConverter::convertToHomeAdminDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EmployeeTaskAssigedDTO> getAssignedTasks(Integer taskId) {
        List<TaskAssignmentEntity> taskAssignments = taskAssignmentRepository.findByTaskId(taskId);
        List<EmployeeTaskAssigedDTO> employeeTaskAssigedDTOs = new ArrayList<>();
        for (TaskAssignmentEntity taskAssignmentEntity : taskAssignments) {
            EmployeeTaskAssigedDTO employeeTaskAssigedDTO = EmployeeTaskAssigedDTO.builder()
                    .employeeName(taskAssignmentEntity.getStaff().getName())
                    .jobName(taskAssignmentEntity.getStaff().getJob().getJobName())
                    .departmentName(taskAssignmentEntity.getStaff().getDepartment().getName())
                    .assignedDate(DateFormatter.formatToVietnamese(taskAssignmentEntity.getAssignedDate()))
                    .personalStatus(taskAssignmentEntity.getPersonalStatus())
                    .completedDate(DateFormatter.formatToVietnamese(taskAssignmentEntity.getCompletedDate()))
                    .submitUrl(taskAssignmentEntity.getSubmitUrl())
                    .build();
            employeeTaskAssigedDTOs.add(employeeTaskAssigedDTO);
        }
        return employeeTaskAssigedDTOs;
    }
}
