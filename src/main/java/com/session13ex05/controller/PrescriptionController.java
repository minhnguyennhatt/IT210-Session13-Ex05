package com.session13ex05.controller;

import com.session13ex05.model.Medicine;
import com.session13ex05.model.Prescription;
import com.session13ex05.model.PrescriptionDetail;
import com.session13ex05.repository.MedicineRepository;
import com.session13ex05.repository.PrescriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.beans.PropertyEditor;
import java.beans.PropertyEditorSupport;
import java.util.List;

@Controller
@RequestMapping("/prescriptions")
@Transactional // Bắt buộc phải có để mở Transaction cho SessionFactory
public class PrescriptionController {

    @Autowired
    private PrescriptionRepository repository;

    @Autowired
    private MedicineRepository medicineRepository;

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Medicine.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) throws IllegalArgumentException {
                if (text != null && !text.isEmpty()) {
                    Long id = Long.parseLong(text);
                    setValue(medicineRepository.findById(id));
                }
            }
        });
    }

    // Hiển thị danh sách & Tìm kiếm
    @GetMapping
    public String listPrescriptions(@RequestParam(name = "searchCode", required = false) String searchCode, Model model) {
        List<Prescription> list;
        if (searchCode != null && !searchCode.isEmpty()) {
            list = repository.findByPatientCode(searchCode);
        } else {
            list = repository.findAllWithDetails();
        }
        model.addAttribute("prescriptions", list);
        return "prescription/list";
    }

    // Trả về Form tạo mới
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        // Khởi tạo 1 form trống (kèm 1 detail mặc định để render form HTML)
        Prescription formObj = new Prescription();
        formObj.addDetail(new PrescriptionDetail());
        model.addAttribute("prescription", formObj);

        // Lấy danh sách thuốc để hiển thị trong dropdown
        List<Medicine> medicines = medicineRepository.findAll();
        model.addAttribute("medicines", medicines);

        return "prescription/form";
    }

    // Xử lý lưu dữ liệu
    @PostMapping("/save")
    public String savePrescription(@ModelAttribute("prescription") Prescription prescription, RedirectAttributes ra) {
        // Validation thủ công: Kiểm tra số lượng thuốc
        for (PrescriptionDetail detail : prescription.getDetails()) {
            if (detail.getQuantity() == null || detail.getQuantity() <= 0) {
                ra.addFlashAttribute("errorMsg", "Lỗi: Số lượng thuốc phải lớn hơn 0!");
                return "redirect:/prescriptions/new"; // Quay lại form báo lỗi
            }
            // Đảm bảo mapping 2 chiều trước khi lưu
            detail.setPrescription(prescription);
        }

        repository.save(prescription);
        ra.addFlashAttribute("successMsg", "Lưu đơn thuốc thành công!");
        return "redirect:/prescriptions";
    }
}
