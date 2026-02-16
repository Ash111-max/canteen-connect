package com.example.orderservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import java.util.List;

@Controller
public class WebController {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private OrderRepository orderRepository;

    // ✅ UPDATED: Service URLs using service names
    private static final String MENU_SERVICE = "http://MENU-SERVICE";
    private static final String WALLET_SERVICE = "http://WALLET-SERVICE";
    private static final String NOTIFICATION_SERVICE = "http://NOTIFICATION-SERVICE";

    // 1. ROOT URL -> Show Welcome Page
    @GetMapping("/")
    public String showWelcomePage() {
        return "welcome";
    }

    // 2. Show Home Page After Login
    @GetMapping("/home")
    public String showHome(Model model, jakarta.servlet.http.HttpSession session) {
        System.out.println("🏠 HOME PAGE: Session ID=" + session.getId());
        String rollNumber = (String) session.getAttribute("user");
        System.out.println("🏠 HOME PAGE: rollNumber from session='" + rollNumber + "'");

        if (rollNumber == null) {
            System.out.println("❌ HOME PAGE: No user in session, redirecting to login");
            return "redirect:/login";
        }

        String menuUrl = MENU_SERVICE + "/menu";
        try {
            DTOs.MenuItemDTO[] menuItems = restTemplate.getForObject(menuUrl, DTOs.MenuItemDTO[].class);
            model.addAttribute("menuItems", menuItems);
            model.addAttribute("rollNumber", rollNumber);
            System.out.println("✅ HOME PAGE: Successfully loaded for user: " + rollNumber);
        } catch (Exception e) {
            model.addAttribute("error", "Menu Service is down!");
        }
        return "home";
    }

    // 3. Handle the Order from UI
    @GetMapping("/order-ui/place")
    public String placeOrderUI(@RequestParam Long itemId,
            Model model,
            jakarta.servlet.http.HttpSession session) {

        String rollNumber = (String) session.getAttribute("user");
        if (rollNumber == null) {
            return "redirect:/login";
        }

        String resultMessage = "";
        String status = "success";

        try {
            // A. Check Menu & Get Item Details
            String menuUrl = MENU_SERVICE + "/menu/" + itemId;
            DTOs.MenuItemDTO item = restTemplate.getForObject(menuUrl, DTOs.MenuItemDTO.class);

            if (item == null) {
                throw new RuntimeException("Item not found!");
            }

            // B. Check Stock Availability
            if (item.quantity <= 0) {
                throw new RuntimeException("Item is SOLD OUT!");
            }

            // C. Deduct Wallet Balance
            String walletUrl = WALLET_SERVICE + "/wallet/deduct?rollNumber=" + rollNumber + "&amount=" + item.price;
            restTemplate.postForObject(walletUrl, null, DTOs.WalletDTO.class);

            // D. Update Stock
            int newQty = item.quantity - 1;
            String stockUrl = MENU_SERVICE + "/menu/updateStock/" + item.id + "/" + newQty;

            try {
                restTemplate.postForObject(stockUrl, null, DTOs.MenuItemDTO.class);
                System.out.println("✅ Stock updated: Item ID " + item.id + " -> New Qty: " + newQty);
            } catch (Exception e) {
                System.err.println("❌ FAILED TO UPDATE STOCK for Item ID: " + item.id);
                e.printStackTrace();
            }

            // E. Save Order
            FoodOrder order = new FoodOrder(rollNumber, itemId, item.price, "CONFIRMED");
            orderRepository.save(order);

            // F. Send Notification
            String notifyUrl = NOTIFICATION_SERVICE + "/notify/send?rollNumber=" + rollNumber +
                    "&message=Order Placed: " + item.name;
            try {
                restTemplate.postForObject(notifyUrl, null, String.class);
            } catch (Exception e) {
                System.out.println("Notification service unavailable");
            }

            resultMessage = "✅ Success! Ordered " + item.name + ". Order ID: " + order.getId();

        } catch (Exception e) {
            resultMessage = "❌ Order Failed: " + e.getMessage();
            status = "error";
        }

        // Reload the menu to show updated quantities
        String menuUrl = MENU_SERVICE + "/menu";
        DTOs.MenuItemDTO[] menuItems = restTemplate.getForObject(menuUrl, DTOs.MenuItemDTO[].class);
        model.addAttribute("menuItems", menuItems);

        model.addAttribute("message", resultMessage);
        model.addAttribute("status", status);
        model.addAttribute("rollNumber", rollNumber);

        return "home";
    }

    // 4. Show Order History Page
    @GetMapping("/history")
    public String showHistoryPage(Model model, jakarta.servlet.http.HttpSession session) {
        String rollNumber = (String) session.getAttribute("user");
        if (rollNumber == null) {
            return "redirect:/login";
        }

        List<FoodOrder> orders = orderRepository.findByRollNumber(rollNumber);
        model.addAttribute("orders", orders);
        model.addAttribute("rollNumber", rollNumber);

        return "history";
    }

    // 5. Show Login Page
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    // 6. Show Signup Page
    @GetMapping("/signup")
    public String showSignupPage() {
        return "signup";
    }

    // 7. Wallet page (MUST use /wallet-ui to avoid conflict with /wallet/** API
    // route)
    @GetMapping("/wallet-ui")
    public String showWalletPage(Model model, jakarta.servlet.http.HttpSession session) {
        String rollNumber = (String) session.getAttribute("user");
        if (rollNumber == null) {
            return "redirect:/login";
        }

        // Fetch wallet details
        String walletUrl = WALLET_SERVICE + "/wallet/" + rollNumber;
        try {
            DTOs.WalletDTO wallet = restTemplate.getForObject(walletUrl, DTOs.WalletDTO.class);
            model.addAttribute("balance", (wallet != null) ? wallet.balance : "Unavailable");
        } catch (Exception e) {
            model.addAttribute("balance", "Error fetching balance");
        }

        return "wallet";
    }

    // 8. Admin pages
    @GetMapping("/admin")
    public String showAdminPage() {
        return "admin";
    }

    @GetMapping("/admin-login")
    public String showAdminLoginPage() {
        return "admin-login";
    }

    // 9. Forgot Password Page
    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "forgot-password";
    }

    // 10. Reset Password Page
    @GetMapping("/reset-password")
    public String showResetPasswordPage() {
        return "reset-password";
    }
}