
package in.kajalCoder.taskflow.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SettingController {

        @GetMapping("/settings")
        public String settings(Model model) {
                model.addAttribute("activePage", "settings");
                return "settings/index";
        }

}
