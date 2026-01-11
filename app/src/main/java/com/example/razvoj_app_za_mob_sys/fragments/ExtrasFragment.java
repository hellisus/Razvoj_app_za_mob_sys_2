package com.example.razvoj_app_za_mob_sys.fragments;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.OrientationEventListener;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.razvoj_app_za_mob_sys.R;
import com.example.razvoj_app_za_mob_sys.utils.SoundManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Fragment za dodatne funkcije
 * Sadrži: WebView, SMS Manager, OrientationEventListener
 * 
 * @author Josip Mihajlović MIT 18/24
 */
public class ExtrasFragment extends Fragment {
    
    // UI elementi - Orijentacija
    private ImageView imgOrientation;
    private TextView tvOrientationValue;
    private TextView tvRotationDegrees;
    
    // UI elementi - SMS
    private TextInputEditText etSmsPhone;
    private TextInputEditText etSmsMessage;
    private MaterialButton btnSendSms;
    
    // UI elementi - WebView
    private TextInputEditText etWebUrl;
    private MaterialButton btnLoadWeb;
    private WebView webView;
    private ProgressBar progressBar;
    
    // UI elementi - Zvuk
    private MaterialButton btnSoundSuccess;
    private MaterialButton btnSoundError;
    private MaterialButton btnSoundClick;
    
    // OrientationEventListener
    private OrientationEventListener orientationListener;
    
    // Sound Manager
    private SoundManager soundManager;
    
    // Permission launcher za SMS
    private ActivityResultLauncher<String> smsPermissionLauncher;
    
    // Podaci za SMS (čuvaju se dok se ne dobije dozvola)
    private String pendingPhone;
    private String pendingMessage;
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        soundManager = SoundManager.getInstance(requireContext());
        
        // Registruj launcher za SMS dozvolu
        smsPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    // Dozvola dobijena, pošalji SMS
                    if (pendingPhone != null && pendingMessage != null) {
                        sendSmsInternal(pendingPhone, pendingMessage);
                    }
                } else {
                    soundManager.playError();
                    Toast.makeText(requireContext(), 
                        getString(R.string.toast_permission_denied), Toast.LENGTH_SHORT).show();
                }
            }
        );
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_extras, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Inicijalizuj UI elemente
        initViews(view);
        
        // Postavi OrientationEventListener
        setupOrientationListener();
        
        // Postavi WebView
        setupWebView();
        
        // Postavi listenere
        setupListeners();
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Uključi orientation listener
        if (orientationListener != null && orientationListener.canDetectOrientation()) {
            orientationListener.enable();
        }
    }
    
    @Override
    public void onPause() {
        super.onPause();
        // Isključi orientation listener
        if (orientationListener != null) {
            orientationListener.disable();
        }
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Očisti WebView
        if (webView != null) {
            webView.destroy();
        }
    }
    
    /**
     * Inicijalizuje reference ka UI elementima
     */
    private void initViews(View view) {
        // Orijentacija
        imgOrientation = view.findViewById(R.id.imgOrientation);
        tvOrientationValue = view.findViewById(R.id.tvOrientationValue);
        tvRotationDegrees = view.findViewById(R.id.tvRotationDegrees);
        
        // SMS
        etSmsPhone = view.findViewById(R.id.etSmsPhone);
        etSmsMessage = view.findViewById(R.id.etSmsMessage);
        btnSendSms = view.findViewById(R.id.btnSendSms);
        
        // WebView
        etWebUrl = view.findViewById(R.id.etWebUrl);
        btnLoadWeb = view.findViewById(R.id.btnLoadWeb);
        webView = view.findViewById(R.id.webView);
        progressBar = view.findViewById(R.id.progressBar);
        
        // Zvuk
        btnSoundSuccess = view.findViewById(R.id.btnSoundSuccess);
        btnSoundError = view.findViewById(R.id.btnSoundError);
        btnSoundClick = view.findViewById(R.id.btnSoundClick);
    }
    
    /**
     * Postavlja OrientationEventListener za praćenje rotacije ekrana
     */
    private void setupOrientationListener() {
        orientationListener = new OrientationEventListener(requireContext()) {
            @Override
            public void onOrientationChanged(int orientation) {
                // orientation je ugao u stepenima (0-359), ili -1 ako nije dostupno
                if (orientation == ORIENTATION_UNKNOWN) {
                    return;
                }
                
                // Ažuriraj UI
                updateOrientationUI(orientation);
            }
        };
        
        // Proveri da li uređaj može da detektuje orijentaciju
        if (orientationListener.canDetectOrientation()) {
            orientationListener.enable();
        } else {
            tvOrientationValue.setText("Nije dostupno");
            tvRotationDegrees.setText("-");
        }
    }
    
    /**
     * Ažurira UI na osnovu orijentacije
     */
    private void updateOrientationUI(int orientation) {
        if (!isAdded()) return;
        
        requireActivity().runOnUiThread(() -> {
            // Ažuriraj stepene
            tvRotationDegrees.setText(orientation + "°");
            
            // Odredi orijentaciju
            String orientationName;
            if (orientation >= 315 || orientation < 45) {
                orientationName = getString(R.string.extras_portrait);
                imgOrientation.setRotation(0);
            } else if (orientation >= 45 && orientation < 135) {
                orientationName = getString(R.string.extras_landscape) + " (desno)";
                imgOrientation.setRotation(90);
            } else if (orientation >= 135 && orientation < 225) {
                orientationName = getString(R.string.extras_portrait) + " (obrnuto)";
                imgOrientation.setRotation(180);
            } else {
                orientationName = getString(R.string.extras_landscape) + " (levo)";
                imgOrientation.setRotation(270);
            }
            
            tvOrientationValue.setText(orientationName);
        });
    }
    
    /**
     * Postavlja WebView sa potrebnim podešavanjima
     */
    private void setupWebView() {
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        
        // WebViewClient za učitavanje unutar aplikacije
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);
            }
        });
        
        // WebChromeClient za progress bar
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }
        });
    }
    
    /**
     * Postavlja listenere za sve dugmiće
     */
    private void setupListeners() {
        // Dugme za slanje SMS-a
        btnSendSms.setOnClickListener(v -> {
            soundManager.playClick();
            sendSms();
        });
        
        btnSendSms.setOnLongClickListener(v -> {
            soundManager.playNotification();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_long_click), Toast.LENGTH_SHORT).show();
            return true;
        });
        
        // Dugme za učitavanje web stranice
        btnLoadWeb.setOnClickListener(v -> {
            soundManager.playClick();
            loadWebPage();
        });
        
        btnLoadWeb.setOnLongClickListener(v -> {
            soundManager.playNotification();
            // Učitaj podrazumevanu stranicu
            etWebUrl.setText(R.string.webview_url);
            loadWebPage();
            return true;
        });
        
        // Dugmići za testiranje zvukova
        btnSoundSuccess.setOnClickListener(v -> {
            soundManager.playSuccess();
            Toast.makeText(requireContext(), "Zvuk uspeha", Toast.LENGTH_SHORT).show();
        });
        
        btnSoundSuccess.setOnLongClickListener(v -> {
            soundManager.playNotification();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_long_click), Toast.LENGTH_SHORT).show();
            return true;
        });
        
        btnSoundError.setOnClickListener(v -> {
            soundManager.playError();
            Toast.makeText(requireContext(), "Zvuk greške", Toast.LENGTH_SHORT).show();
        });
        
        btnSoundError.setOnLongClickListener(v -> {
            soundManager.playNotification();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_long_click), Toast.LENGTH_SHORT).show();
            return true;
        });
        
        btnSoundClick.setOnClickListener(v -> {
            soundManager.playClick();
            Toast.makeText(requireContext(), "Zvuk klika", Toast.LENGTH_SHORT).show();
        });
        
        btnSoundClick.setOnLongClickListener(v -> {
            soundManager.playDelete();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_long_click), Toast.LENGTH_SHORT).show();
            return true;
        });
    }
    
    /**
     * Šalje SMS poruku
     */
    private void sendSms() {
        String phone = etSmsPhone.getText() != null ? 
            etSmsPhone.getText().toString().trim() : "";
        String message = etSmsMessage.getText() != null ? 
            etSmsMessage.getText().toString().trim() : "";
        
        // Validacija
        if (phone.isEmpty() || message.isEmpty()) {
            soundManager.playError();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_fill_fields), Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Proveri dozvolu
        if (ContextCompat.checkSelfPermission(requireContext(), 
                Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            sendSmsInternal(phone, message);
        } else {
            // Sačuvaj podatke i zatraži dozvolu
            pendingPhone = phone;
            pendingMessage = message;
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS);
        }
    }
    
    /**
     * Interno slanje SMS-a (nakon provere dozvole)
     */
    private void sendSmsInternal(String phone, String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phone, null, message, null, null);
            
            soundManager.playSuccess();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_sms_sent), Toast.LENGTH_SHORT).show();
            
            // Očisti polja
            etSmsMessage.setText("");
        } catch (Exception e) {
            soundManager.playError();
            Toast.makeText(requireContext(), 
                getString(R.string.toast_sms_failed) + ": " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Učitava web stranicu u WebView
     */
    private void loadWebPage() {
        String url = etWebUrl.getText() != null ? 
            etWebUrl.getText().toString().trim() : "";
        
        if (url.isEmpty()) {
            soundManager.playError();
            Toast.makeText(requireContext(), 
                "Unesite URL adresu", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Dodaj http:// ako nije prisutan
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
            etWebUrl.setText(url);
        }
        
        progressBar.setVisibility(View.VISIBLE);
        webView.loadUrl(url);
    }
}
