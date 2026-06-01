package utils.language.languages

import utils.language.Strings

object EnglishStrings : Strings {


    override val repairAgency: String
        get() = "Repair Agency?"
    override val yourMobileNumberOptional: String
        get() = "Your Mobile Number(optional)"
    override val noHistoryFound: String
        get() = "No history found"
    override val paymentSuccessButPolicyNotCreated: String
        get() = "Payment Success But Policy Not Created"
    override val paymentFailure: String
        get() = "Payment Failure"
    override val notLinkWithNajam: String
        get() = "Not Link With Najam"
    override fun nationalIdNotExist(nationalId: String): String {
        return "National ID $nationalId is not linked to your account. Would you like to add it"
    }
    override val highPrice: String
        get() = "High Price"
    override val lowPrice: String
        get() = "Low Price"
    override val bestValue: String
        get() = "Best Value"
    override val ibanDoesNotBelongToPolicyHolder: String
        get() = "IBAN does not belong to policyholder"
    override val bankName: String
        get() = "Bank Name"
    override val summeryDetails: String
        get() = "Summery Details"
    override val noResultFound: String
        get() = "No Result Found"
    override val error: String
        get() = "Error"
    override val good: String
        get() = "Good"
    override val veryGood: String
        get() = "Very Good"
    override val excellent: String
        get() = "Excellent"
    override val recommended: String
        get() = "Recommended"
    override val satisfactory: String
        get() = "Satisfactory"
    override val weValueYourFeedback: String
        get() = "We value your feedback!"
    override val thankYouForYourFeedback: String
        get() = "Thank you for your feedback!"
    override val offerForInsurance: String
        get() = "Offer For Insurance"
    override val edit: String
        get() = "Edit"
    override val copied: String
        get() = "Copied"
    override val makeModelDescription: String
        get() = "By clicking next i declare that make , model and chassis are correct"
    override val missingVehicleData: String
        get() = "Missing vehicle data"
    override val referral: String
        get() = "Referral"
    override val tagLine: String
        get() = "Insure with us and Trust in Allah"
    override val malPractice: String
        get() = "Mal practice"
    override val addToCompare: String
        get() = "Add to compare"
    override val healthInsurance: String
        get() = "Health Insurance"
    override val motorInsurance: String
        get() = "Motor Insurance"
    override fun promoCodeSuccessMessage(promoCodeAmount: String): String {
        return "Great news! Your promo code gives you a discount of $promoCodeAmount."
    }

    override val offOnYourNextOrder : String
        get() = "Off on your next policy"
    override val commissionDescription: String
        get() = "Note : The discount is applied from the broker's commission."

    override val youHaveReceivedASpecialDiscount: String
        get() = "You have received a special discount"
    override val congratulations: String
        get() = "Congratulations"

    override val goBack: String
        get() = "Go Back"
    override val pleaseEnterYourNationalIdAndTheMobileNoLinkedToIt: String
        get() = "Please Enter Your National Id And The Mobile No Linked To It"
    override val authorizedPolicyHolders: String
        get() = "Authorized Policyholders"
    override val changeMobileNumber: String
        get() = "Change Mobile Number"

    override val noCitiesAvailable: String
        get() = "No Cities Available"
    override val noCityFoundFor: String
        get() = "No City Found For "
    override val loadingCities: String
        get() = "Loading Cities..."
    override val endDate: String
        get() = "End Date"
    override val selectType: String
        get() = "Select Type"
    override val selectCompany: String
        get() = "Select Company"
    override val filterData: String
        get() = "Filter Data"
    override val notLinkWithMPHealth: String
        get() = "Not link with MP Health"
    override val notLinkWithHealthAssociation: String
        get() = "Not link with health association"
    override val other: String
        get() = "Other"
    override val filterText: String
        get() = "Filter"

    override val pendingQuotes: String
        get() = "Pending Quotes"
    override val validQuotes: String
        get() = "Valid Quotes"

    override val graphFilter: String
        get() = "Graph Filter"

    override val lastYear: String
        get() = "Last year"
    override val currentYear: String
        get() = "Current Year"
    override val lastMonth: String
        get() = "Last Month"
    override val currentMonth: String
        get() = "Current Month"

    override val commission: String
        get() = "Commission"

    override val TPLPCommission: String
        get() = "TPLP Commission"
    override val CompCommission: String
        get() = "Comp Commission"
    override val TPLCommission: String
        get() = "TPL Commission"

    override val validUntil: String
        get() = "Valid Until"

    override val normalCommission: String
        get() = "Normal Commission"
    override val health: String
        get() = "Health"
    override val active: String
        get() = "Active"
    override val transitionsPerDay: String
        get() = "Transitions Per Day"
    override val agentClass: String
        get() = "Agent Class"
    override val companyUnifiedNumber: String
        get() = "Company Unified Number"
    override val proceed: String
        get() = "Proceed"
    override val motor: String
        get() = "Motor"
    override val agentSettings: String
        get() = "Agent Settings"
    override fun maximumDriversFor100Percent(
        noOfDrivers: Int,
        pHNotDriverAndSizeOne : Boolean ,
        totalPercentage: Int
    ): String {
        val additionalText = if (pHNotDriverAndSizeOne) "add driver" else ""
        return "Maximum Drivers for 100%: (Now $noOfDrivers for $totalPercentage % ) $additionalText"
    }
    override fun sessionEndingDes(remainingTime: String): String {
        return "It seems you're inactive. Your session will end in $remainingTime seconds."
    }

    override val ncdEligibilityError: String
        get() = "NCD Eligibility Error"

    override val enterOldPassword: String
        get() = "Enter old password"
    override val passwordGuide: String
        get() = "Choose a strong password to keep your personal information safe."
    override val secureYourAccount: String
        get() = "Secure your account"
    override val repeatNewPassword: String
        get() = "Repeat new password"
    override val enterNewPassword: String
        get() = "Enter new password"

    override val deleteAccountDes: String
        get() = "Permanently delete your account and all data. This action cannot be undone."

    override val accountSettings: String
        get() = "ACCOUNT SETTINGS"

    override val verifiedMember: String
        get() = "Verified Member"
    override val personalInfo: String
        get() = "PERSONAL INFO"

    override val inactive: String
        get() = "Inactive"

    override val accountDeletedSuccessfully: String
        get() = "Account deleted successfully"

    override val yesDelete: String
        get() = "Yes, Delete"

    override val deleteDescription: String
        get() = "Are you sure you want to delete your account?"

    override val deleteAccount: String
        get() = "Delete Account"

    override val enter6DigitCode: String
        get() = "Enter 6-digit code"
    override val secret: String
        get() = "Secret"
    override val qrCodeGuideText: String
        get() = "Scan the QR code in your Authenticator"
    override val totpDialogTitle: String
        get() = "Enter 6-digit code from your authenticator app"

    override val twoFAuthentication: String
        get() = "2F Authentication"
    override val loginWithTOTP: String
        get() = "Login with TOTP"

    override val goToHome: String
        get() = "Go to home"

    override val softLaunchMessage: String
        get() = "Platform is under soft launch"

    override val aboutUs: String
        get() = "About Us"

    override val insuranceAuthorityDesc: String
        get() = "Under the supervision and control of the Insurance Authority"

    override val byEmail: String
        get() = "By Email"

    override val bySms: String
        get() = "By SMS"

    override val sendLink: String
        get() = "Send link"

    override val weFoundMultipleAddresses: String
        get() = "We have found multiple address cities registered for your id. Please select one."
    override val noteLargeCityMoreExpensive: String
        get() = "Note: Large cities usually are more expensive than smaller cities"

    override val finalPricePromoHint: String
        get() = "This will be the final price if promo applied on payment page"

    override val acceptTermsAndConditionDesc: String
        get() = "You must agree to terms and conditions."

    override val coOwnerDesc: String
        get() = "Insurance for co-owners"

    override val nationalIDIqamaIDInTam: String
        get() = "National ID/Iqama ID/ in Tam"
    override val authorizedDriver: String
        get() = "Authorized Driver"
    override val vehicleChassis: String
        get() = "Vehicle Chassis"

    override val exitDesc: String
        get() = "Are you sure you want to exit?"
    override val exitApp: String
        get() = "Exit App"

    override val manufactureYearRequired: String
        get() = "Manufacture Year Required"
    override val discountAvailable: String
        get() = "Discount Available"

    override val serverError: String
        get() = "Server Error"

    override val loading: String
        get() = "Loading..."

    override val invoiceValidUntil: String
        get() = "Invoice is valid until"

    override val howToPayDescription: String
        get() = "You can pay your bill through one of your bank channels using the following steps."

    override val sadadStep5: String
        get() = "5. Type number of Invoice that already sent to you through phone number"

    override val sadadStep4: String
        get() = "4. Select service type (Bills payment)"

    override val sadadStep3: String
        get() = "3. Select Biller company"

    override val sadadStep2: String
        get() = "2. Select SADAD payment/Add Invoice"

    override val sadadStep1: String
        get() = "1. Select Payment"
    override val billAmount: String
        get() = "Bill Amount"
    override val sadadNumber: String
        get() = "Sadad Number"
    override val billerCode: String
        get() = "Biller Code"
    override val billerName: String
        get() = "Biller Name"

    override val sadadBillerDetails: String
        get() = "SADAD Biller Details:"

    override val remove: String
        get() = "Remove"

    override val pleaseSelectUpToThreeQuotesForComparison: String
        get() = "Please select up to 3 quotes for comparison"
    override val mainBenefits: String
        get() = "Main Benefits"

    override val features: String
        get() = "Feature"
    override val select: String
        get() = "Select"

    override val compare: String
        get() = "Compare"

    override val youHaveSurplusAmount: String
        get() = "You've a surplus discount of "

    override val policyHolderIsNotADriver: String
        get() = "Policy Holder Is Not A Driver"
    override val additionalFeedbackOptional: String
        get() = "Additional feedback (optional)"

    override val HowWasTheOverallAppUI: String
        get() = "How was the overall app UI"
    override val howWasTheVarietyOfQuotes: String
        get() = "How was the variety of quotes"
    override val exit: String
        get() = "Exit"

    override val iWantToContinue: String
        get() = "I want to continue"

    override val sessionEndingSoon: String
        get() = "Session ending soon!"
    override val enterTheFourDigitPaymentOtp: String
        get() = "Enter The 4 Digit Payment OTP"
    override val pleaseWaitWhileWeFetchQuotes: String
        get() = "Please wait while we fetch quotes..."
    override val showLess: String
        get() = "Show Less"
    override val previous: String
        get() = "Previous"

    override val policy: String
        get() = "Policy"
    override val thankYouForYourPayment: String
        get() = "Thank you for your payment!"

    override val yourPolicyIsBeingGeneratedDes: String
        get() = "Your policy is being generated. we'll notify you once it is ready."

    override val selectYourCityDescription: String
        get() = "Enter your city by searching below. Make sure the city you select matches your national address."

    override val login: String
        get() = "Login"

    override val message: String
        get() = "Message"
    override val submitting: String
        get() = "Submitting..."
    override val thankYourForContacting: String
        get() = "Thank you for contacting us. Our team will get reply as soon as possible"

    override val contactUs: String
        get() = "Contact Us"

    override val services: String
        get() = "Services"

    override val fingerPrintDisabled: String
        get() = "Fingerprint disabled"

    override val disableFingerPrint: String
        get() = "Disable Biometric"

    override val enableFingerPrintForQuickAccess: String
        get() = "Enable FingerPrint For Quick Access"

    override val enabled: String
        get() = "Enabled"

    override val loginInstantlyWithoutTypingYourPassword: String
        get() = "Login Instantly Without Typing Your Password"

    override val enableFingerPrintForQuickAndSecureAccess: String
        get() = "Enable Biometric For Quick & Secure Access"
    override val enable: String
        get() = "Enable Biometric"

    override val loginSuccessfully: String
        get() = "Login Successfully"

    override val loginWithFingerPrint: String
        get() = "Login Using Biometric"

    override val usePattern: CharSequence
        get() = "Use Pattern"
    override val pleaseUseYourFingerprintToLoginToOfferAccount: CharSequence
        get() = "Please use your fingerprint to login to Offer Account"
    override val AuthenticationRequired: CharSequence
        get() = "Authentication Required"

    override val cityDoesNotMatchDes: String
        get() = "The city you selected does not match the city in your national address.Your city has been updated. Please click ok to retrieve quotes again."
    override val cityDoesNotMatch: String
        get() = "City Does Not Match"

    override val proceedToPay: String
        get() = "Proceed To Pay"

    override val vehicleValueMustBeAtLeast1000: String
        get() = "Vehicle Value must be at least 1000"

    override val issueDate: String
        get() = "Issue Date"
    override val company: String
        get() = "Company"
    override val registerSecurelyUsingYourNationalId: String
        get() = "Register Securely Using Your National ID."
    override val yourDataPrivacyIsOurPriority: String
        get() = "Your Data privacy is our priority."
    override val pleaseMakeSureThatTheMobileNumberYourEnterBelongsToYou: String
        get() = "Please make sure that the mobile number you enter belongs to you."
    override val loginHere: String
        get() = "Login Here"
    override val drivers: String
        get() = "Drivers"
    override val policyData: String
        get() = "Policy Data"
    override val nationalAddress: String
        get() = "National Address"
    override val vehicleModel: String
        get() = "Vehicle Model"
    override val policyholderName: String
        get() = "Policyholder Name"
    override val vehicleMake: String
        get() = "Vehicle Make"
    override val quotesReferenceId: String
        get() = "Quotes Reference ID"
    override val policyholderDetails: String
        get() = "Policyholder Details"
    override val quoteValidFor: String
        get() = "Quote Valid For"
    override val discount: String
        get() = "Discount"
    override val showMore: String
        get() = "Show More"
    override val freeBenefits: String
        get() = "Free Benefits"
    override val additionalBenefits: String
        get() = "Additional Benefits"
    override val invalidNationalIdOrDateOfBirth: String
        get() = "Invalid National Id or Date of birth"
    override val yourAbsherOtpVerified: String
        get() = "Your Absher OTP verified"
    override val otpSentToYourRegisteredMobile: String
        get() = "OTP sent to your registered mobile number"
    override val otpSentToYourAbsherRegisteredMobile: String
        get() = "OTP sent to your Absher registered mobile number"
    override val vehicleValue: String
        get() = "Vehicle Value"
    override val deductibleValue: String
        get() = "Deductible Value"
    override val refNo: String
        get() = "Ref No"
    override val quotesSharedSuccessFully: String
        get() = "Quotes Shared Successfully"
    override val yes: String
        get() = "Yes"
    override val no: String
        get() = "No"
    override val areYouSureYouWantToShareThisQuotesWithClient: String
        get() = "Are you sure you want to share this quotes with client"
    override val confirmation: String
        get() = "Confirmation"
    override val shareQuoteWithClient: String
        get() = "Share Quote With Client"
    override val somethingWentWrong: String
        get() = "Something Went Wrong"
    override val getAnotherGuote: String
        get() = "Get another quote"
    override val oopsSorry: String
        get() = "Oops Sorry!"
    override val policyCreatedSuccessfully: String
        get() = "Policy Created Successfully"
    override val policyPriceAmount: String
        get() = "Policy Price Amount"
    override val offerDiscount: String
        get() = "Offer Discount"
    override val surplusAmount: String
        get() = "Surplus Amount"
    override val pay: String
        get() = "Pay"
    override val promocodeIsNotValid: String
        get() = "Promo code is not valid"
    override val promoCodeIsRequired: String
        get() = "Promo Code is required"
    override val promoCode: String
        get() = "Promo Code"
    override val searchCity: String
        get() = "Search City"
    override val citySelectionDescription: String
        get() = "Enter your city by searching below. Make sure the city you select matches your national address."
    override val selectYourCity: String
        get() = "Select Your City"
    override val apiTimeOut: String
        get() = "Payment status check timeout"
    override val invalidCheckoutIdFormate: String
        get() = "Invalid payment ID format"
    override val invalidCheckoutId: String
        get() = "invalid checkout id"
    override val phoneNumberChangedSuccessfully: String
        get() = "Phone number changed successfully"
    override val mobileNotLinkedWithYourNationalId: String
        get() = "Your mobile number has not been linked to your national ID"
    override val updateMobile: String
        get() = "Update Mobile"
    override val invalidPassword: String
        get() = "At least 8 characters with uppercase, lowercase, number & symbol."
    override val invalidIban: String
        get() = "Invalid IBAN"
    override val nationalidOrIqama: String
        get() = "National ID / Iqama"
    override val changeEmail: String
        get() = "Change email"
    override val confirmEmail: String
        get() = "Confirm Email"
    override val verifyEmail: String
        get() = "Verify Email"
    override val verificationEmailSent: String
        get() = "Verification email sent"
    override val pleaseVerifyYourEmailBeforePaying: String
        get() = "Please verify your email before paying"
    override val close: String
        get() = "Close"
    override val reUpload: String
        get() = "Re Upload"
    override val uploadVehicleImages: String
        get() = "Upload vehicle images"
    override val emailOrMobileNumber: String
        get() = "Email / Mobile Number"
    override val pressBackAgainToExit: String
        get() = "Press back again to exit"
    override val monthIsRequired: String
        get() = "Month is required"
    override val yearIsRequired: String
        get() = "Year is required"
    override val paymentFailed: String
        get() = "Payment Failed"
    override val thankYou: String
        get() = "Thank you!"
    override val otpVerificationFailed: String
        get() = "Otp verification failed"
    override val continue_: String
        get() = "Continue"
    override val addedAt: String
        get() = "Added at"
    override val failedToSendOtp: String
        get() = "Failed to send otp"
    override val addPolicyHolder: String
        get() = "Add Policy Holder"
    override val addedPolicyHolders: String
        get() = "Policy Holders"
    override val selectProductType: String
        get() = "Select product"
    override val products: String
        get() = "Products"
    override val product: String
        get() = "Product"
    override val retry: String
        get() = "Retry"
    override val delete: String
        get() = "Delete"
    override val areYouSureYouWantToDelete: String
        get() = "Are you sure you want to delete the driver"
    override val deleteDriverQ: String
        get() = "Delete driver"
    override val policyType: String
        get() = "Policy Type"
    override val goToQuote: String
        get() = "Go to quotes"
    override val cardHolder: String
        get() = "Card holder"
    override val payNow: String
        get() = "Pay now"
    override val cardNumber: String
        get() = "Card number"
    override val selectDate: String
        get() = "select a date first"
    override val couponCode: String
        get() = "Coupon Code"
    override val applyText: String
        get() = "Apply"
    override val quotesReference: String
        get() = "Quotes Reference"
    override val policyExpiryDate: String
        get() = "Policy Expiry Date"
    override val insuranceType: String
        get() = "Insurance Type"
    override val policyIssueDate: String
        get() = "Policy Issue Date"
    override val policyEffectiveDate: String
        get() = "Policy Effective Date"
    override val policyDetails: String
        get() = "Policy Details"
    override val driversInformation: String
        get() = "Drivers Information"
    override val address: String
        get() = "Address"
    override val policyHolderId: String
        get() = "Policy Holder ID"
    override val policyHolderInformation: String
        get() = "Policy Holder Information"
    override val repairMethod: String
        get() = "Repair Method"
    override val color: String
        get() = "Color"
    override val plateNumber: String
        get() = "Plate Number"
    override val vehicleMakeSlashModel: String
        get() = "Vehicle Make / Model"
    override val agency: String
        get() = "Agency"
    override val workshop: String
        get() = "Workshop"
    override val moreDetailsDescription: String
        get() = "Some insurance companies are asking for more details like Vehicle Night Parking, Expected KM per year"
    override val comprehensiveDescription: String
        get() = "Offers broader protection, including damages to your own vehicle."
    override val thirdPartyDescription: String
        get() = "In the event of an accident, you'd seek to shield yourself from legal and financial responsibilities for third-party damages."
    override val thirdDashPartyInsurance: String
        get() = "Third-Party Insurance"
    override val chooseYourCoverageType: String
        get() = "Choose Your Coverage Type"
    override val vehicleEstimatedValue: String
        get() = "Vehicle Estimated Value"
    override val purposeOfUse: String
        get() = "Purpose of Use"
    override val carDetails: String
        get() = "Car Details"
    override val vehicleInformation: String
        get() = "Vehicle Information"
    override val iAcceptTheTermsAndConditionsAndTheInsuranceCompanysTermsAndConditions: String
        get() = "I Accept the Terms and Conditions and the Insurance Company's Terms and Conditions"
    override val iAgreeThatTheEstimatedValueForThisVehicleIs: String
        get() = "I Agree that the Estimated Value for this Vehicle is "
    override val iHaveReadAndAcceptAllTheDetailsWrittenInQuotePageAndThisPage: String
        get() = "I have read and accept all the details written in Quote Page and this Page"
    override val iAcceptAllOfTheBelow: String
        get() = "I Accept All Of The Below"
    override val optional: String
        get() = "Optional"
    override val vatNumber: String
        get() = "VAT Number"
    override val saIBANNumber: String
        get() = "SA IBAN Number"
    override val iBANNumber: String
        get() = "IBAN Number"
    override val iBANNumberOptional: String
        get() = "IBAN Number (Optional)"
    override val invalidIbanFormat: String
        get() = "Invalid IBAN format"
    override val ibanIsRequired: String
        get() = "IBAN is required"
    override val postCode: String
        get() = "Post Code"
    override val postcodeIsRequired: String
        get() = "Postcode is required"
    override val country: String
        get() = "Country"
    override val state: String
        get() = "State"
    override val stateIsRequired: String
        get() = "State is required"
    override val city: String
        get() = "City"
    override val cityIsRequired: String
        get() = "City is required"
    override val street: String
        get() = "Street"
    override val streetIsRequired: String
        get() = "Street is required"
    override val mobileNumber: String
        get() = "Mobile Number"
    override val lastName: String
        get() = "Last Name"
    override val lastNameIsRequired: String
        get() = "Last Name is required"
    override val firstNameIsRequired: String
        get() = "First Name is required"
    override fun includesAllFeesAndTaxes(percentage : String): String
         = "This includes all taxes, fees and ${percentage} broker commission"
    override val billingInformation: String
        get() = "Billing Information"
    override val totalAmount: String
        get() = "Total Amount"
    override val VAT: String
        get() = "VAT"
    override val subTotal: String
        get() = "Sub Total"
    override val occasionDiscount: String
        get() = "Occasion Discount"
    override val loyaltyDiscount: String
        get() = "Loyalty Discount"
    override val promoDiscount: String
        get() = "Promo Discount"
    override val ncdDiscount: String
        get() = "NCD Discount"
    override val basicPremium: String
        get() = "Basic Premium"
    override val invalidSequenceNumber: String
        get() = "Invalid Sequence Number"
    override val sequenceNoShouldBe10CharacterLong: String
        get() = "Sequence No should be 10 Character Long"
    override val sequenceNumberIsRequired: String
        get() = "Sequence Number is required"
    override val invalidCustomCard: String
        get() = "Invalid Custom Card"
    override val idShouldBe10CharacterLong: String
        get() = "National ID must be 10 digits."
    override val invalidNationalId: String
        get() = "Invalid National Id"
    override val invalidAmount: String
        get() = "Invalid Amount"
    override val vehicleValueCantBeEmpty: String
        get() = "Vehicle Value can't be empty"
    override val errorWhileCreatingInvoice: String
        get() = "Error while creating invoice"
    override val comprehensive: String
        get() = "Comprehensive"
    override val thirdParty: String
        get() = "Third Party"
    override val totalDiscount: String
        get() = "Total Discount"
    override val viewPolicyDetails: String
        get() = "View Policy Details"
    override val startDate: String
        get() = "Start Date"
    override val nationalIDSlashIqamaIDSlashCompanyUnifiedIDSeller: String
        get() = "National ID/Iqama ID/Company Unified ID(Seller)"
    override val nationalIDSlashIqamaIDSlashCompanyUnifiedIDBuyer: String
        get() = "National ID/Iqama ID/Company Unified ID(Buyer)"
    override val sequenceNumber: String
        get() = "Sequence Number"
    override val nationalIDSlashIqamaIDSlashCompanyUnifiedID: String
        get() = "National ID/Iqama ID/Company Unified ID"
    override val selectEffectiveDate: String
        get() = "Select Effective Date"
    override val selectAOption: String
        get() = "Select an Option"
    override val next: String
        get() = "Next"
    override val byClickingNextIAuthorize: String
        get() = "By clicking Next, I authorize Offer to access my personal and vehicle information to generate insurance quotes."
    override val byClickingNext: String
        get() = "By clicking Next, I grant Offer Insurance Brokerage Ltd permission to use my information to obtain quotes from relevant agencies as necessary. See our, Privacy Policy."
    override val getQuotes: String
        get() = "Get Quotes"
    override val youCanAddEditOrRemove: String
        get() = "You Can Add Edit Or Remove"
    override val editList: String
        get() = "Edit List"
    override val effectiveDate: String
        get() = "Effective Date"
    override val nationalIDSlashIqamaIDSlashCompanyUnifiedIDNEWOwner: String
        get() = "National ID/Iqama ID/Company Unified ID(New Owner)"
    override val unableToParseResponse: String
        get() = "Unable to parse response"
    override val updateDriver: String
        get() = "Update Driver"
    override val mobileNumberShouldStartWith05Or5: String
        get() = "Mobile Number should start with 05 or 5"
    override val invalidMobileNumber: String
        get() = "Invalid Mobile Number"
    override val mobileNumberIsRequired: String
        get() = "Mobile Number is required"
    override val nationalIdIsRequired: String
        get() = "National ID is required"
    override val successfullyUploaded: String
        get() = "Successfully Uploaded"
    override val byteArrayCannotBeNull: String
        get() = "ByteArray cannot be null"
    override val vin: String
        get() = "VIN"
    override val leftSide: String
        get() = "Left Side"
    override val rightSide: String
        get() = "Right Side"
    override val rear: String
        get() = "Rear"
    override val front: String
        get() = "Front"
    override val gallery: String
        get() = "Gallery"
    override val camera: String
        get() = "Camera"
    override val paymentInProgressCheckingPaymentStatus: String
        get() = "Payment in progress... ! Checking payment status"
    override val paymentReceivedHangTightWhileWeFinalizeYourPolicy: String
        get() = "Payment received! Hang tight while we finalize your policy—almost there!..."
    override val letsGetStarted: String
        get() = "Let's Get Started"
    override val getStarted: String
        get() = "Get Started"
    override val discoverAmazingFeatures: String
        get() = "Discover Amazing Features"
    override val discover: String
        get() = "Discover"
    override val compareTopOffersAndGetInsuredIn90JustSeconds: String
        get() = "Compare top offers and get insured in 90 just seconds"
    override val theMostTrustedInsurancePlatform: String
        get() = "The Most Trusted Insurance Platform"
    override val unknownErrorOccurred: String
        get() = "Unknown Error Occurred"
    override val passwordsDoNotMatch: String
        get() = "Passwords do not match"
    override val invalidUserName: String
        get() = "Invalid User Name"
    override val knowMoreAboutTypes: String
        get() = "Know More About Types"
    override val getSpecializedCoverageForCustomOrImportedCars: String
        get() = "Get Specialized Coverage For Custom Or Imported Cars"
    override val easilyTransferInsuranceForYourNewlyPurchasedCar: String
        get() = "Easily Transfer Insurance For Your Newly Purchased Car"
    override val protectYourCarWithComprehensiveInsuranceCoverage: String
        get() = "Protect Your Car With Comprehensive Insurance Coverage"
    override val buyMotorInsurance: String
        get() = "Buy Motor Insurance"
    override val invalidEmailFormat: String
        get() = "Invalid Email Format"
    override val activeQuotes: String
        get() = "Active Quotes"
    override val policies: String
        get() = "Policies"
    override val enterTheFourDigitOtp: String
        get() = "Enter the 4-digit OTP"
    override val noDataFound: String
        get() = "No Data Found"
    override val empty: String
        get() = "Empty"
    override val ok: String
        get() = "Ok"
    override val inCaseOfAccidentAndClaimWakalaFixOfApprovedWarshas: String
        get() = "In Case Of Accident And Claim Wakala Fix Of Approved Warshas"
    override val modificationReason: String
        get() = "Modification Reason(optional)"
    override val anyModification: String
        get() = "Any Modification"
    override val transmissionType: String
        get() = "Transmission Type"
    override val accidentCount: String
        get() = "Accident Count"
    override val vehicleParkedAtNight: String
        get() = "Vehicle Parked At Night"
    override val expectedKMPerYear: String
        get() = "Expected KM Per Year"
    override val otherDetails: String
        get() = "Other Details"
    override val search: String
        get() = "Search"
    override val buyPolicy: String
        get() = "Buy Policy"
    override val additionalCoverages: String
        get() = "Additional Coverages"
    override val whatIsCoveredQuestionMark: String
        get() = "What is Covered "
    override val theAmountThatYouWillPayIfYouRaiseAClaimWithTheInsuranceCompany: String
        get() = "The amount that you will pay if you raise a claim with the Insurance Company"
    override val deductible: String
        get() = "Deductible"
    override val drivingPercentage: String
        get() = "Driving Percentage"
    override val deleteDriver: String
        get() = "Delete Driver"
    override val driversList: String
        get() = "Drivers List"
    override val done: String
        get() = "Done"
    override val vehicleSpecification: String
        get() = "Vehicle Specification(optional)"
    override val addDriver: String
        get() = "Add Driver"
    override val addLicence: String
        get() = "Add Licence"
    override val licenceValidFor: String
        get() = "Licence Valid For"
    override val drivingLicenceCountry: String
        get() = "Driving Licence Country"
    override val licence: String
        get() = "Licence"
    override val driverNOCLastFiveYears: String
        get() = "Driver NOC Last Five Years"
    override val driverNOALastFiveYears: String
        get() = "Driver NOA Last Five Years"
    override val driverBusinessCity: String
        get() = "Driver Business City"
    override val trafficViolation: String
        get() = "Traffic Violation"
    override val healthCondition: String
        get() = "Health Condition"
    override val noOfChildrenBelow16: String
        get() = "No of Children Below 16"
    override val education: String
        get() = "Education"
    override val driverRelationship: String
        get() = "Driver Relationship"
    override val vehicleNightParking: String
        get() = "Vehicle Night Parking"
    override val dobYear: String
        get() = "DOB Year"
    override val dobMonth: String
        get() = "DOB Month"
    override val addNewDriver: String
        get() = "Add New Driver"
    override val phoneNumberMustBeTenDigits: String
        get() = "Phone number must be 10 digits long"
    override val oldPassword: String
        get() = "Old Password"
    override val name: String
        get() = "Name"
    override val userProfile: String
        get() = "User Profile"
    override val yourTicketCreatedSuccessfully: String
        get() = "Your Ticket Created Successfully"
    override val failToCreateTicket: String
        get() = "Failed to create ticket"
    override val selectSequenceNo: String
        get() = "Select Sequence Number"
    override val submit: String
        get() = "Submit"
    override val yourQuery: String
        get() = "Your Query"
    override val noPurchaseHistoryFound: String
        get() = "No purchase history found"
    override val fieldIsRequired: String
        get() = "This field is required"
    override val subject: String
        get() = "Subject"
    override val createdAt: String
        get() = "Created At"
    override val ticketNo: String
        get() = "Ticket Number"
    override val noTicketsCreatedYet: String
        get() = "No tickets created yet"
    override val firstName: String
        get() = "First Name"
    override val createTicket: String
        get() = "Create Ticket"
    override val save: String
        get() = "Save"
    override val thirtyDaysBefore: String
        get() = "30 days before"
    override val fifteenDaysBefore: String
        get() = "15 days before"
    override val sevenDaysBefore: String
        get() = "7 days before"
    override val notifyMeAboutInsuranceExpiry: String
        get() = "Notify me about insurance expiry"
    override val VALID: String
        get() = "Valid"
    override val EXPIRED: String
        get() = "Expired"
    override val status: String
        get() = "Status"
    override val expireDate: String
        get() = "Expire Date"
    override val policyStatus: String
        get() = "Policy Status"
    override val SUCCESS: String
        get() = "Success"
    override val PENDING: String
        get() = "Pending"
    override val amount: String
        get() = "Amount"
    override val referenceNo: String
        get() = "Reference Number"
    override val paymentStatus: String
        get() = "Payment Status"
    override val nationalID: String
        get() = "National ID"
    override val expiredIn: String
        get() = "Expired In"
    override val quotesRefId: String
        get() = "Quotes Reference ID"
    override val type: String
        get() = "Type"
    override val driverId: String
        get() = "Driver ID"
    override val customNumber: String
        get() = "Custom Number"
    override val plateNo: String
        get() = "Plate Number"
    override val manufactureYear: String
        get() = "Manufacture Year"
    override val make: String
        get() = "Make"
    override val mobile: String
        get() = "Mobile"
    override val fullName: String
        get() = "Full Name"
    override val dateOfBirth: String
        get() = "Date of Birth"
    override val nationalId: String
        get() = "National ID"
    override val expireOn: String
        get() = "Expires On"
    override val policyNumber: String
        get() = "Policy Number"
    override val expiredPolicies: String
        get() = "Expired Policies"
    override val activePolicies: String
        get() = "Active Policies"
    override val cancel: String
        get() = "Cancel"
    override val areYouSureYouWantToLogout: String
        get() = "Are you sure you want to logout"
    override val logoutQuestionMark: String
        get() = "Logout"
    override val tickets: String
        get() = "Tickets"
    override val purchasedPolicies: String
        get() = "Purchased Policies"
    override val orders: String
        get() = "Orders"
    override val quotes: String
        get() = "Quotes"
    override val policyHolder: String
        get() = "PolicyHolder"
    override val vehicle: String
        get() = "Vehicle"
    override val driverProfiles: String
        get() = "Driver Profiles"
    override val dashboard: String
        get() = "Dashboard"
    override val insurance: String
        get() = "Insurance"
    override val profile: String
        get() = "Profile"
    override val tryAgain: String
        get() = "Try Again"
    override val failToGetServices: String
        get() = "Failed to get services"
    override val startNow: String
        get() = "Start Now"
    override val loginOrSignUp: String
        get() = "Login or Sign Up"
    override val logout: String
        get() = "Logout"
    override val changePhone: String
        get() = "Change Phone"
    override val changePassword: String
        get() = "Change Password"
    override val downloadReceipt: String
        get() = "Download Receipt"
    override val downloadIssuePolicy: String
        get() = "Download Issue Policy"
    override val download: String
        get() = "Download"
    override val timeRemaining: String
        get() = "Time Remaining"
    override val nationalIdWithStar: String
        get() = "National ID *"
    override val enterOTP: String
        get() = "Enter OTP"
    override val countryCode: String
        get() = "+966"
    override val mobileNoWithStar: String
        get() = "Mobile Number *"
    override val signUpSuccessfully: String
        get() = "Signed Up Successfully!"
    override val selectSeqNo: String
        get() = "Select Sequence Number"
    override val selectTicketType: String
        get() = "Select Ticket Type"
    override val sequenceNo: String
        get() = "Sequence Number"
    override val selectYourInsurance: String
        get() = "Select Your Insurance"
    override val payment: String
        get() = "Payment"
    override val customCard: String
        get() = "Custom Card"
    override val ownerTransfer: String
        get() = "Owner Transfer"
    override val insureYourVehicle: String
        get() = "Insure Your Vehicle"
    override val unauthenticated: String
        get() = "Unauthenticated"
    override val pleaseLoginToContinue: String
        get() = "Please login to continue"
    override val updatePassword: String
        get() = "Change Password"
    override val confirmPassword: String
        get() = "Confirm Password"
    override val newPassword: String
        get() = "New Password"
    override val privacyPolicy: String
        get() = "Privacy Policy"
    override val andText: String
        get() = " and "
    override val termsAndConditions: String
        get() = "Terms and Conditions"
    override val mobileNumberNotAvailable: String
        get() = "Mobile number not available"
    override val noInfoFound: String
        get() = "No information found"
    override val verifyOtp: String
        get() = "Verify OTP"
    override val sendOtp: String
        get() = "Send OTP"
    override val emailNotAvailable: String
        get() = "Email not available"
    override val resendOTP: String
        get() = "Resend OTP"
    override val otp: String
        get() = "OTP"
    override val iAgreeWith: String
        get() = "I agree with "
    override val passwordValidationMessage: String
        get() = "Password must be at least 8 characters"
    override val passwordIsRequired: String
        get() = "Password is required"
    override val emailIsRequired: String
        get() = "Email is required"
    override val alreadyHaveAccount: String
        get() = "Already have an account"
    override val register: String
        get() = "Register"
    override val signUp: String
        get() = "Sign Up"
    override val doNotHaveAccount: String
        get() = "Don't have an account"
    override val forgotPassword: String
        get() = "Forgot Password"
    override val password: String
        get() = "Password"
    override val email: String
        get() = "Email"
    override val emailStar: String
        get() = "Email *"
    override val signIn: String
        get() = "Sign In"
    override val changeLanguage: String
        get() = "Change Language"
    override val notificationSettings: String
        get() = "Notification Settings"
    override val settings: String
        get() = "Settings"
    override val welcome: String
        get() = "Welcome"
    override val buttonLabel: String
        get() = "Change Language"
}