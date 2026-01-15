package com.example.learnmad1; // USE YOUR ACTUAL PACKAGE NAME

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class LandingPageActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landing_page);

        // Set up click listeners
        setupDownloadButton();
        setupCourseCategories();
        setupFooterLinks();
        setupSocialMediaLinks();

        // Add the Get Started button setup
        setupGetStartedButton();
    }

    private void setupGetStartedButton() {
        // Change Button to CardView
        CardView getStartedButton = findViewById(R.id.getStartedButton);
        if (getStartedButton != null) {
            getStartedButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(LandingPageActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish(); // Optional: close landing page
                }
            });
        }
    }

    private void setupDownloadButton() {
        CardView downloadButton = findViewById(R.id.downloadButton);
        if (downloadButton != null) {
            downloadButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openGooglePlayStore();
                }
            });
        }
    }

    private void openGooglePlayStore() {
        try {
            // Use your actual package name
            String packageName = getPackageName();
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("market://details?id=" + packageName));
            startActivity(intent);
        } catch (Exception e) {
            // Fallback to browser
            String appUrl = "https://play.google.com/store/apps/details?id=" + getPackageName();
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(appUrl));
            startActivity(intent);
        }
    }

    private void setupCourseCategories() {
        // UI/UX Design
        CardView uiUxCard = findViewById(R.id.uiUxCard);
        if (uiUxCard != null) {
            uiUxCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("UI/UX Design Courses Selected");
                }
            });
        }

        // Kotlin Fundamentals
        CardView kotlinCard = findViewById(R.id.kotlinCard);
        if (kotlinCard != null) {
            kotlinCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Kotlin Fundamentals Courses Selected");
                }
            });
        }

        // Information Security
        CardView securityCard = findViewById(R.id.securityCard);
        if (securityCard != null) {
            securityCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Information Security Courses Selected");
                }
            });
        }

        // Data Storage
        CardView dataStorageCard = findViewById(R.id.dataStorageCard);
        if (dataStorageCard != null) {
            dataStorageCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Data Storage Courses Selected");
                }
            });
        }

        // APIs & Networking
        CardView apiCard = findViewById(R.id.apiCard);
        if (apiCard != null) {
            apiCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("APIs & Networking Courses Selected");
                }
            });
        }

        // Multimedia Apps
        CardView multimediaCard = findViewById(R.id.multimediaCard);
        if (multimediaCard != null) {
            multimediaCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Multimedia Apps Courses Selected");
                }
            });
        }
    }

    private void setupFooterLinks() {
        // Company Links
        TextView aboutLink = findViewById(R.id.aboutLink);
        if (aboutLink != null) {
            aboutLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("About Learn MAD");
                }
            });
        }

        TextView careersLink = findViewById(R.id.careersLink);
        if (careersLink != null) {
            careersLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Careers at Learn MAD");
                }
            });
        }

        TextView blogLink = findViewById(R.id.blogLink);
        if (blogLink != null) {
            blogLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Visit our Blog");
                }
            });
        }

        // Community Links
        TextView forumsLink = findViewById(R.id.forumsLink);
        if (forumsLink != null) {
            forumsLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Community Forums");
                }
            });
        }

        TextView discordLink = findViewById(R.id.discordLink);
        if (discordLink != null) {
            discordLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Join our Discord");
                }
            });
        }

        TextView eventsLink = findViewById(R.id.eventsLink);
        if (eventsLink != null) {
            eventsLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Upcoming Events");
                }
            });
        }

        // Legal Links
        TextView privacyLink = findViewById(R.id.privacyLink);
        if (privacyLink != null) {
            privacyLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Privacy Policy");
                }
            });
        }

        TextView termsLink = findViewById(R.id.termsLink);
        if (termsLink != null) {
            termsLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Terms of Service");
                }
            });
        }

        TextView cookieLink = findViewById(R.id.cookieLink);
        if (cookieLink != null) {
            cookieLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showToast("Cookie Policy");
                }
            });
        }
    }

    private void setupSocialMediaLinks() {
        // Facebook
        TextView facebookLink = findViewById(R.id.facebookLink);
        if (facebookLink != null) {
            facebookLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openSocialMedia("https://facebook.com/learnmad");
                }
            });
        }

        // Twitter
        TextView twitterLink = findViewById(R.id.twitterLink);
        if (twitterLink != null) {
            twitterLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openSocialMedia("https://twitter.com/learnmad");
                }
            });
        }

        // Instagram
        TextView instagramLink = findViewById(R.id.instagramLink);
        if (instagramLink != null) {
            instagramLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openSocialMedia("https://instagram.com/learnmad");
                }
            });
        }

        // LinkedIn
        TextView linkedinLink = findViewById(R.id.linkedinLink);
        if (linkedinLink != null) {
            linkedinLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openSocialMedia("https://linkedin.com/company/learnmad");
                }
            });
        }
    }

    private void openSocialMedia(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(url));
        startActivity(intent);
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}