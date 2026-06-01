package utils.language.languages

import utils.language.Strings

object ArabicStrings : Strings {

    override val invalidPassword: String
        get() = "يجب أن تتكون من 8 أحرف على الأقل وتحتوي على حرف كبير وصغير ورقم ورمز."

    override val confirmEmail: String get() = "تأكيد البريد الإلكتروني"

    override val verifyEmail: String get() = "تحقق من البريد الإلكتروني"

    override fun promoCodeSuccessMessage(promoCodeAmount: String): String {
        return "أخبار رائعة! يمنحك رمز الخصم تخفيضًا بقيمة "
    }

    override val previous: String
        get() = "السابق"

    override val iBANNumberOptional: String
        get() = "رقم ايبان (اختياري)"

    override fun maximumDriversFor100Percent(
        noOfDrivers: Int,
        pHNotDriverAndSizeOne: Boolean,
        totalPercentage: Int
    ): String {
        val additionalText = if (pHNotDriverAndSizeOne) "إضافة سائق" else ""
        return " $additionalText ( %$totalPercentage ل $noOfDrivers الحد الأقصى للسائقين بنسبة 100٪ : (الآن "
    }

    override fun sessionEndingDes(remainingTime: String): String {
        return "${remainingTime}يبدو أنك غير نشط. ستنتهي جلستك خلال ثانية "
    }

    override val ncdEligibilityError: String
        get() = "خطأ في أهلية NCD"

    override val repeatNewPassword: String
        get() = "كرر كلمة المرور الجديدة"
    override val enterNewPassword: String
        get() = "أدخل كلمة مرور جديدة"

    override val enterOldPassword: String
        get() = "أدخل كلمة المرور القديمة"
    override val passwordGuide: String
        get() = "اختر كلمة مرور قوية لحماية معلوماتك الشخصية."
    override val secureYourAccount: String
        get() = "قم بتأمين حسابك."

    override val deleteAccountDes: String
        get() = "احذف حسابك وجميع البيانات بشكل دائم. لا يمكن التراجع عن هذا الإجراء."

    override val accountSettings: String
        get() = "إعدادات الحساب"

    override val verifiedMember: String
        get() = "عضو معتمد"
    override val personalInfo: String
        get() = "معلومات شخصية"

    override val inactive: String
        get() = "غير نشط"

    override val accountDeletedSuccessfully: String
        get() = "تم حذف الحساب بنجاح"

    override val yesDelete: String
        get() = "نعم، حذف"

    override val deleteDescription: String
        get() = "هل أنت متأكد من أنك تريد حذف حسابك؟"

    override val deleteAccount: String
        get() = "حذف الحساب"


    override val enter6DigitCode: String
        get() = "أدخل الرمز المكون من 6 أرقام"
    override val secret: String
        get() = "سر"
    override val qrCodeGuideText: String
        get() = "امسح رمز الاستجابة السريعة في تطبيق Authenticator الخاص بك"
    override val twoFAuthentication: String
        get() = "المصادقة ثنائية العوامل"

    override val loginWithTOTP: String
        get() = " تسجيل الدخول باستخدام معرف كلمة المرور الوقتية "


    override val totpDialogTitle: String
        get() = "أدخل الرمز المكون من 6 أرقام من تطبيق المصادقة الخاص بك"


    override val goToHome: String
        get() = "اذهب إلى المنزل"

    override val softLaunchMessage: String
        get() = "المنصة تعمل في فترة الاطلاق التجريبي"

    override val aboutUs: String
        get() = "عننا"

    override val insuranceAuthorityDesc: String
        get() = "تحت إشراف ورقابة هيئة التأمين"

    override val byEmail: String
        get() = "Send link by email"
    override val bySms: String
        get() = "Send link by SMS"
    override val sendLink: String
        get() = "Send link"

    override val weFoundMultipleAddresses: String
        get() = " لقد وجدنا أكثر من عنوان وطني مسجل باسمك. يرجى اختيار العنوان المناسب "
    override val noteLargeCityMoreExpensive: String
        get() = "ملاحظة: عادةً ما تكون المدن الكبيرة أغلى في التأمين من المدن الصغيرة."

    override val finalPricePromoHint: String
        get() = "هذا سيكون السعر النهائي اذا قمت باستخدام كود الخصم في صفحة السداد"

    override val acceptTermsAndConditionDesc: String
        get() = "يجب أن توافق على الشروط والأحكام."

    override val coOwnerDesc: String
        get() = "تأمين للمالكين المشتركين"

    override val nationalIDIqamaIDInTam: String
        get() = "ادخل رقم الهوية/الاقامة للمفوض في خدمة  تم"
    override val authorizedDriver: String
        get() = " سائق مفوض"

    override val repairAgency: String
        get() = "اصلاح بالوكالة؟"

    override val vehicleChassis: String
        get() = "رقم الهيكل"
    override val exitDesc: String
        get() = "فضلا تأكيد تسجيل الخروج؟"
    override val exitApp: String
        get() = "خروج من التطبيق"

    override val manufactureYearRequired: String
        get() = "سنة الصنع مطلوبة"

    override val offOnYourNextOrder: String
        get() = "على خصم على طلبك التالي "

    override val commissionDescription: String
        get() = "ملاحظة: التخفيض على عمولتنا كوسيط فقط."

    override val discountAvailable: String
        get() = "التخفيض متاح"

    override val highPrice: String
        get() = "سعر مرتفع"
    override val lowPrice: String
        get() = "سعر منخفض"
    override val bestValue: String
        get() = "أفضل قيمة"
    override val youHaveReceivedASpecialDiscount: String
        get() = "لديك خصم خاص"
    override val congratulations: String
        get() = "تهانينا"
    override val copied: String
        get() = "نسخ"

    override val serverError: String
        get() = "خطأ في الخادم"

    override val invoiceValidUntil: String
        get() = "الفاتورة صالحة لغاية"
    override val howToPayDescription: String
        get() = " يمكنك دفع فاتورتك من خلال إحدى قنواتك المصرفية باتباع الخطوات التالية."
    override val sadadStep5: String
        get() = "5.أدخل رقم الفاتورة التي تم إرسالها إليك بالفعل عبر رقم الهاتف "
    override val sadadStep4: String
        get() = "4.حدد نوع الخدمة (دفع الفواتير)"
    override val sadadStep3: String
        get() = "3. حدد اسم المفوتر "
    override val sadadStep2: String
        get() = "2.حدد الدفع بالسداد/إضافة فاتورة "
    override val sadadStep1: String
        get() = "1. اختر المدفوعات"
    override val billAmount: String
        get() = "مبلغ الفاتورة"
    override val sadadNumber: String
        get() = "رقم فاتورة سداد"
    override val billerCode: String
        get() = "رمز المفوتر"
    override val billerName: String
        get() = "اسم المفوتر"
    override val sadadBillerDetails: String
        get() = "تفاصيل مفوتر سداد:"
    override val loading: String
        get() = "معالجة ..."

    override val remove: String
        get() = "حذف"
    override val ibanDoesNotBelongToPolicyHolder: String
        get() = "رقم IBAN لا ينتمي إلى حامل الوثيقة"
    override val bankName: String
        get() = "اسم البنك"
    override val summeryDetails: String
        get() = "تفاصيل الفاتورة"

    override val recommended: String
        get() = "موصى به"

    override val edit: String
        get() = "تعديل"

    override val policy: String
        get() = "وثيقة التامين"

    override val referral: String
        get() = "تحويل عملاء"


    override val makeModelDescription: String
        get() = "بالنقر على ”التالي“ فإنني أؤكد بأن اسم ماركة السيارة والموديل ورقم الهيكل المدخله صحيحة."

    override val noResultFound: String
        get() = "لم يعثر على نتائج ..."

    override val missingVehicleData: String
        get() = "بعض بيانات المركبة مفقوده"

    override val good: String
        get() = "جيد"

    override val veryGood: String
        get() = "جيد جداً"

    override val excellent: String
        get() = "ممتاز"

    override val satisfactory: String
        get() = "مقبول"

    override val addToCompare: String
        get() = "أضف للمقارنة"

    override val pleaseSelectUpToThreeQuotesForComparison: String
        get() = "يرجى اختيار ما يصل إلى 3 عروض أسعار للمقارنة"

    override val mainBenefits: String
        get() = "المنافع الأساسية"

    override val features: String
        get() = "الخصائص"

    override val select: String
        get() = "اختيار"

    override val compare: String
        get() = "قارن"

    override val youHaveSurplusAmount: String
        get() = "لديك خصم إضافي من الفائض قدره"

    override val policyHolderIsNotADriver: String
        get() = "مالك المركبة ليس سائق"

    override val error: String
        get() = "خطأ"

    override val additionalFeedbackOptional: String
        get() = "ملاحظات إضافية (اختياري)"

    override val HowWasTheOverallAppUI: String
        get() = "كيف كان سهولة استخدامك للتطبيق ؟"

    override val howWasTheVarietyOfQuotes: String
        get() = "كيف كانت تنوع عروض الأسعار؟"

    override val weValueYourFeedback: String
        get() = "  نحن نقدر ملاحظاتك !"

    override val thankYouForYourFeedback: String
        get() = "شكراً على تعليقاتك!"

    override val exit: String
        get() = "خروج"
    override val iWantToContinue: String
        get() = "أرغب بالاستمرار"

    override val sessionEndingSoon: String
        get() = "الجلسة ستنتهي قريبًا!"

    override val pleaseWaitWhileWeFetchQuotes: String
        get() = "يرجى الانتظار حتى نحصل على عروض الأسعار..."

    override val showLess: String
        get() = "عرض مختصر"

    override val offerForInsurance: String
        get() = "منصة أوفر لمقارنة اسعار التأمين"


    override val yourMobileNumberOptional: String
        get() = "رقم هاتفك المحمول (اختياري)"

    override val tagLine: String
        get() = "أمّن معنا وتوكل على الله-"

    override val malPractice: String
        get() = " تأمين الأخطاء الطبية"

    override val healthInsurance: String
        get() = "التأمين الصحي"

    override val motorInsurance: String
        get() = "تأمين السيارات"

    override val noHistoryFound: String
        get() = "لم يتم العثور على أي سجل ..."

    override val notLinkWithMPHealth: String
        get() = "لم يتم الربط  مع سجلك التأميني "

    override val notLinkWithHealthAssociation: String
        get() = "لم يتم الربط تأمينك الصحي مع سجلك التأميني"

    override val other: String
        get() = "أخرى"

    override val thankYouForYourPayment: String
        get() = "شكرا لسداد مدفوعاتك!"

    override val yourPolicyIsBeingGeneratedDes: String
        get() = "جاري إنشاء وثيقة تأمينك وسيتم اشعارك برسالة إذا أصبحت جاهزة"

    override val authorizedPolicyHolders: String
        get() = "السائق المفوض"

    override val goBack: String
        get() = "رجوع"

    override val pleaseEnterYourNationalIdAndTheMobileNoLinkedToIt: String
        get() = "يرجى إدخال رقم هويتك الوطنية ورقم هاتف جوال مرتبط بها"

    override val changeMobileNumber: String
        get() = "تعديل رقم الجوال"

    override val noCitiesAvailable: String
        get() = "لا توجد مدن متاحة"
    override val noCityFoundFor: String
        get() = "لم يتم العثور على مدينة "
    override val loadingCities: String
        get() = "تحميل المدن..."

    override val selectYourCityDescription: String
        get() = "أدخل مدينتك من خلال البحث أدناه. تأكد من أن المدينة التي تختارها تتطابق مع عنوانك الوطني."

    override val login: String
        get() = "دخول"

    override val endDate: String
        get() = "تاريخ الصلاحية"
    override val selectType: String
        get() = "اختر النوع"
    override val selectCompany: String
        get() = "اختر الشركة"
    override val filterData: String
        get() = "تصفية البيانات"

    override val filterText: String
        get() = "تصفية"

    override val pendingQuotes: String
        get() = "عروض معلقة"
    override val validQuotes: String
        get() = "عروض صالحة"

    override val proceed: String
        get() = "نفذ الإجراء"

    override val validUntil: String
        get() = "صالح حتى"

    override val graphFilter: String
        get() = "تصفية الرسم البياني"

    override val lastYear: String
        get() = "السنة الأخيرة"
    override val currentYear: String
        get() = "السنة الحالية"
    override val lastMonth: String
        get() = "الشهر الماضي"
    override val currentMonth: String
        get() = "الشهر الأخير"
    override val commission: String
        get() = "العمولة"
    override val TPLPCommission: String
        get() = "عمولة تأمين الإلزامي بلس"
    override val CompCommission: String
        get() = "عمولة التأمين الشامل"
    override val TPLCommission: String
        get() = "عمولة التأمين الإلزامي"
    override val normalCommission: String
        get() = "العمولة العادية"
    override val health: String
        get() = "الصحي"
    override val active: String
        get() = "نشط"
    override val transitionsPerDay: String
        get() = "العمليات حسب اليوم"
    override val agentClass: String
        get() = "تصنيف الوكيل"
    override val companyUnifiedNumber: String
        get() = "رقم الشركة الموحد"
    override val motor: String
        get() = "السيارات"
    override val agentSettings: String
        get() = "إعدادات الوكيل"
    override val message: String
        get() = "رسالة"
    override val submitting: String
        get() = "ارسال..."
    override val thankYourForContacting: String
        get() = "شكراً على اتصالك بنا. سيقوم فريقنا بالرد عليك في أقرب وقت ممكن."

    override val contactUs: String
        get() = " يمكنك التواصل معنا"

    override val services: String
        get() = "الخدمات"

    override val fingerPrintDisabled: String
        get() = " الدخول بالبصمة معطل"

    override val disableFingerPrint: String
        get() = "تعطيل الدخول بالبصمة "

    override val enableFingerPrintForQuickAccess: String
        get() = "تمكين الدخول بالبصمة للوصول السريع"

    override val enabled: String
        get() = "تمكين"

    override val loginInstantlyWithoutTypingYourPassword: String
        get() = "تمكين البصمة للوصول السريع"

    override val enableFingerPrintForQuickAndSecureAccess: String
        get() = "تمكين الدخول بالبصمة للوصول السريع والآمن"

    override val enable: String
        get() = "تمكين"

    override val loginSuccessfully: String
        get() = "تسجيل دخول ناجح"

    override val loginWithFingerPrint: String
        get() = "الدخول بالبصمة"

    override val usePattern: CharSequence
        get() = "استخدام النمط"
    override val pleaseUseYourFingerprintToLoginToOfferAccount: CharSequence
        get() = "يرجى استخدام البصمة لتسجيل الدخول إلى حساب منصة أوفر"
    override val AuthenticationRequired: CharSequence
        get() = "المصادقة مطلوبة"

    override val cityDoesNotMatchDes: String
        get() = "المدينة لا تطابق عنوانك"
    override val cityDoesNotMatch: String
        get() = "المدينة لا تطابق عنوانك"

    override val proceedToPay: String
        get() = "الذهاب لسداد الفاتورة"

    override val vehicleValueMustBeAtLeast1000: String
        get() = "يجب أن تكون قيمة السيارة 1000 على الأقل"

    override val issueDate: String
        get() = "تاريخ الاصدار"

    override val company: String
        get() = "الشركة"

    override val registerSecurelyUsingYourNationalId: String
        get() = "سجل بأمان باستخدام رقم هويتك الوطنية"

    override val yourDataPrivacyIsOurPriority: String
        get() = "خصوصية بياناتك هي أولويتنا"

    override val pleaseMakeSureThatTheMobileNumberYourEnterBelongsToYou: String
        get() = "يرجى التأكد من أن رقم الهاتف المحمول الذي أدخلته مسجل برقم هويتك"
    override val loginHere: String
        get() = "الدخول هنا"
    override val drivers: String
        get() = "السائقين"
    override val policyData: String
        get() = "بيانات وثيقة التأمين"
    override val nationalAddress: String
        get() = "العنوان الوطني"
    override val vehicleModel: String
        get() = "طراز المركبة"

    override val policyholderName: String
        get() = "اسم المالك/المفوض"
    override val vehicleMake: String
        get() = "ماركة السيارة"

    override val quotesReferenceId: String
        get() = "الرقم التسلسلي للعرض"
    override val policyholderDetails: String
        get() = "بيانات المالك/المفوض"

    override val quoteValidFor: String
        get() = "عرض الأسعار صالح ل"

    override val discount: String
        get() = "تخفيض"

    override val showMore: String
        get() = "عرض المزيد"
    override val freeBenefits: String
        get() = "منافع مجانية"
    override val additionalBenefits: String
        get() = "منافع إضافية"

    override val invalidNationalIdOrDateOfBirth: String
        get() = "رقم الهوية الوطنية أو تاريخ الميلاد غير صالح"

    override val paymentSuccessButPolicyNotCreated: String
        get() = "تم الدفع بنجاح ولكن لم يتم إنشاء السياسة"
    override val paymentFailure: String
        get() = "فشل في الدفع"
    override val notLinkWithNajam: String
        get() = "لم يتم الربط مع نجم"

    override val yourAbsherOtpVerified: String
        get() = "تم التحقق من كلمة المرور لمرة واحدة (OTP) الخاصة بك في أبشر"

    override val otpSentToYourRegisteredMobile: String
        get() = "تم إرسال OTP إلى هاتفك المحمول المسجل"
    override val otpSentToYourAbsherRegisteredMobile: String
        get() = "تم إرسال رمز التحقق لمرة واحدة (OTP) إلى هاتفك المحمول المسجل في أبشر"

    override val vehicleValue: String
        get() = "قيمة السيارة"

    override val deductibleValue: String
        get() = "القيمة القابلة للخصم"
    override val refNo: String
        get() = "رقم المرجع"


    override val quotesSharedSuccessFully: String
        get() = "تمت مشاركة العروض بنجاح"
    override val yes: String
        get() = "نعم"
    override val no: String
        get() = "لا"
    override val areYouSureYouWantToShareThisQuotesWithClient: String
        get() = "هل أنت متأكد أنك تريد مشاركة هذا العرض مع العميل؟"
    override val confirmation: String
        get() = "تأكيد"

    override val shareQuoteWithClient: String
        get() = "مشاركة العرض مع العميل"

    override val somethingWentWrong: String
        get() = "حدث خطأ ما"
    override val getAnotherGuote: String
        get() = "احصل على عرض آخر"

    override val oopsSorry: String
        get() = "عذرًا!"

    override val policyCreatedSuccessfully: String
        get() = "تم إنشاء الوثيقة بنجاح"

    override val policyPriceAmount: String
        get() = "قيمة الوثيقة"

    override val offerDiscount: String
        get() = "خصم منصة أوفر"

    override val surplusAmount: String
        get() = "مبلغ الفائض"
    override val pay: String
        get() = "دفع"

    override val promocodeIsNotValid: String
        get() = "رمز الخصم غير صالح"

    override val promoCodeIsRequired: String
        get() = "رمز الخصم مطلوب"
    override val promoCode: String
        get() = "رمز الخصم"

    override val searchCity: String
        get() = "ابحث عن المدينة"

    override val citySelectionDescription: String
        get() = "أدخل مدينتك بالبحث من قائمة البحث ، تأكد من أن المدينة التي تختارها تطابق عنوانك الوطني."

    override val selectYourCity: String
        get() = "اختر مدينتك"

    override val apiTimeOut: String
        get() = "انتهت مهلة الاتصال بالخادم"
    override val invalidCheckoutIdFormate: String
        get() = "تنسيق معرف الدفع غير صالح"
    override val invalidCheckoutId: String
        get() = "معرف الدفع غير صالح"

    override val phoneNumberChangedSuccessfully: String
        get() = "تم تغيير رقم الجوال بنجاح"

    override val mobileNotLinkedWithYourNationalId: String
        get() = "رقم الجوال غير مرتبط برقم الهوية الوطنية"
    override val updateMobile: String
        get() = "تحديث رقم الجوال"

    override val invalidIban: String
        get() = "رقم الآيبان غير صالح"

    override val nationalidOrIqama: String
        get() = "الهوية الوطنية / الإقامة"

    override val changeEmail: String
        get() = "تغيير البريد الإلكتروني"

    override val verificationEmailSent: String
        get() = "تم إرسال بريد التحقق الإلكتروني"

    override val paymentReceivedHangTightWhileWeFinalizeYourPolicy: String
        get() = "تم استلام الدفع! يرجى الانتظار قليلاً بينما نقوم بإتمام وثيقتك..."

    override val cardHolder: String
        get() = "اسم حامل البطاقة"
    override val payNow: String
        get() = "ادفع الآن"
    override val cardNumber: String
        get() = "رقم البطاقة"
    override val close: String
        get() = "إغلاق"
    override val reUpload: String
        get() = "إعادة الرفع"
    override val uploadVehicleImages: String
        get() = "رفع صور المركبة"
    override val policyType: String
        get() = "نوع الوثيقة"
    override val goToQuote: String
        get() = "الانتقال إلى العروض"

    override fun nationalIdNotExist(nationalId: String): String {
        return "الهوية الوطنية $nationalId غير مرتبطة بحسابك. هل ترغب في إضافتها؟"
    }

    override val pleaseVerifyYourEmailBeforePaying: String
        get() = "يرجى التحقق من بريدك الإلكتروني قبل الدفع"

    override val emailOrMobileNumber: String
        get() = "البريد الإلكتروني / رقم الجوال"
    override val pressBackAgainToExit: String
        get() = "اضغط مرة أخرى للخروج"
    override val monthIsRequired: String
        get() = "الشهر مطلوب"
    override val yearIsRequired: String
        get() = "السنة مطلوبة"
    override val paymentFailed: String
        get() = "فشل الدفع"
    override val thankYou: String
        get() = "شكراً لك!"
    override val otpVerificationFailed: String
        get() = "فشل التحقق من الرمز"
    override val continue_: String
        get() = "متابعة"
    override val addedAt: String
        get() = "تمت الإضافة في"
    override val failedToSendOtp: String
        get() = "فشل إرسال الرمز"
    override val addPolicyHolder: String
        get() = "إضافة صاحب بوليصة"
    override val addedPolicyHolders: String
        get() = "الوثائق المضافة"
    override val selectProductType: String
        get() = "اختر نوع المنتج"
    override val products: String
        get() = "المنتجات"
    override val product: String
        get() = "المنتج"
    override val retry: String
        get() = "إعادة المحاولة"
    override val delete: String
        get() = "مسح"
    override val areYouSureYouWantToDelete: String
        get() = "هل أنت متأكد أنك تريد حذف برنامج التشغيل؟"
    override val deleteDriverQ: String
        get() = "حذف السائق ؟"
    override val selectDate: String
        get() = "حدد التاريخ أولا"
    override val couponCode: String
        get() = "رمز كود العرض"
    override val applyText: String
        get() = "تطبيق"
    override val quotesReference: String
        get() = "مرجع العروض"
    override val policyExpiryDate: String
        get() = "تاريخ انتهاء الوثيقة"
    override val insuranceType: String
        get() = "نوع التأمين"
    override val policyIssueDate: String
        get() = "تاريخ إصدار الوثيقة"
    override val policyEffectiveDate: String
        get() = "تاريخ سريان الوثيقة"
    override val policyDetails: String
        get() = "تفاصيل الوثيقة"
    override val driversInformation: String
        get() = "معلومات السائقين"
    override val address: String
        get() = "العنوان"
    override val policyHolderId: String
        get() = "رقم هوية حامل الوثيقة"
    override val policyHolderInformation: String
        get() = "معلومات حامل الوثيقة"
    override val repairMethod: String
        get() = "طريقة الإصلاح"
    override val color: String
        get() = "اللون"
    override val plateNumber: String
        get() = "رقم اللوحة"
    override val vehicleMakeSlashModel: String
        get() = "صنع / موديل السيارة"
    override val agency: String
        get() = "الوكالة"
    override val workshop: String
        get() = "الورشة"
    override val moreDetailsDescription: String
        get() = "تطلب بعض شركات التأمين مزيدًا من التفاصيل مثل مكان وقوف السيارة ليلاً، والمسافة المتوقعة سنويًا"
    override val comprehensiveDescription: String
        get() = "يوفر حماية أوسع تشمل الأضرار التي تلحق بمركبتك"
    override val thirdPartyDescription: String
        get() = "في حالة وقوع حادث، تسعى لحماية نفسك من المسؤوليات القانونية والمالية عن أضرار الطرف الثالث"
    override val thirdDashPartyInsurance: String
        get() = "تأمين الطرف الثالث"
    override val chooseYourCoverageType: String
        get() = "اختر نوع التغطية الخاص بك"
    override val vehicleEstimatedValue: String
        get() = "القيمة التقديرية للمركبة"
    override val purposeOfUse: String
        get() = "غرض الاستخدام"
    override val carDetails: String
        get() = "تفاصيل السيارة"
    override val vehicleInformation: String
        get() = "معلومات المركبة"
    override val iAcceptTheTermsAndConditionsAndTheInsuranceCompanysTermsAndConditions: String
        get() = "أوافق على الشروط والأحكام لمنصة أوفر وشروط وأحكام شركة التأمين"
    override val iAgreeThatTheEstimatedValueForThisVehicleIs: String
        get() = "أوافق أن القيمة التقديرية لهذه المركبة هي"
    override val iHaveReadAndAcceptAllTheDetailsWrittenInQuotePageAndThisPage: String
        get() = "لقد قرأت وأوافق على جميع التفاصيل المكتوبة في صفحة العرض وهذه الصفحة"
    override val iAcceptAllOfTheBelow: String
        get() = "أوافق على جميع ما يلي"
    override val optional: String
        get() = "اختياري"
    override val vatNumber: String
        get() = "رقم ضريبة القيمة المضافة"
    override val saIBANNumber: String
        get() = "رقم الآيبان السعودي"

    override val iBANNumber: String
        get() = "رقم الآيبان"
    override val invalidIbanFormat: String
        get() = "تنسيق الآيبان غير صحيح"
    override val ibanIsRequired: String
        get() = "الآيبان مطلوب"
    override val postCode: String
        get() = "الرمز البريدي"
    override val postcodeIsRequired: String
        get() = "الرمز البريدي مطلوب"
    override val country: String
        get() = "الدولة"
    override val state: String
        get() = "المنطقة"
    override val stateIsRequired: String
        get() = "المنطقة مطلوبة"
    override val city: String
        get() = "المدينة"
    override val cityIsRequired: String
        get() = "المدينة مطلوبة"
    override val street: String
        get() = "الشارع"
    override val streetIsRequired: String
        get() = "الشارع مطلوب"
    override val mobileNumber: String
        get() = "رقم الجوال"
    override val lastName: String
        get() = "اسم العائلة"
    override val lastNameIsRequired: String
        get() = "اسم العائلة مطلوب"
    override val firstNameIsRequired: String
        get() = "الاسم الأول مطلوب"
    override fun includesAllFeesAndTaxes(percentage : String): String
         = "${percentage}يشمل ذلك جميع الضرائب والرسوم وعمولة الوسيط بنسبة "
    override val billingInformation: String
        get() = "معلومات الفواتير"
    override val totalAmount: String
        get() = "الإجمالي"
    override val VAT: String
        get() = "ضريبة القيمة المضافة"
    override val subTotal: String
        get() = "الإجمالي الفرعي"
    override val occasionDiscount: String
        get() = "خصم المناسبة"
    override val loyaltyDiscount: String
        get() = "خصم الولاء"
    override val promoDiscount: String
        get() = "خصم العرض الترويجي"
    override val ncdDiscount: String
        get() = "خصم عدم وجود مطالبات"
    override val basicPremium: String
        get() = "القسط الأساسي"
    override val invalidSequenceNumber: String
        get() = "رقم التسلسل غير صالح"
    override val sequenceNoShouldBe10CharacterLong: String
        get() = "رقم التسلسل يجب أن يكون مكونًا من 9-10 خانات"
    override val sequenceNumberIsRequired: String
        get() = "رقم التسلسل مطلوب"
    override val invalidCustomCard: String
        get() = "بطاقة مخصصة غير صالحة"
    override val idShouldBe10CharacterLong: String
        get() = "الرقم التعريفي يجب أن يكون مكونًا من 10 خانات"
    override val invalidNationalId: String
        get() = "رقم الهوية الوطنية غير صالح"
    override val invalidAmount: String
        get() = "المبلغ غير صالح"
    override val vehicleValueCantBeEmpty: String
        get() = "قيمة المركبة لا يمكن أن تكون فارغة"
    override val errorWhileCreatingInvoice: String
        get() = "خطأ أثناء إنشاء الفاتورة"
    override val comprehensive: String
        get() = "شامل"
    override val thirdParty: String
        get() = "طرف ثالث"
    override val totalDiscount: String
        get() = "إجمالي الخصم"
    override val viewPolicyDetails: String
        get() = "عرض تفاصيل الوثيقة"
    override val startDate: String
        get() = "تاريخ البدء"
    override val nationalIDSlashIqamaIDSlashCompanyUnifiedIDSeller: String
        get() = "رقم الهوية الوطنية / رقم الإقامة / رقم الشركة الموحد (البائع)"
    override val nationalIDSlashIqamaIDSlashCompanyUnifiedIDBuyer: String
        get() = "رقم الهوية الوطنية / رقم الإقامة / رقم الشركة الموحد (المشتري)"
    override val sequenceNumber: String
        get() = "الرقم التسلسلي"
    override val nationalIDSlashIqamaIDSlashCompanyUnifiedID: String
        get() = "رقم الهوية الوطنية / رقم الإقامة / رقم الشركة الموحد"
    override val selectEffectiveDate: String
        get() = "اختر تاريخ السريان"
    override val selectAOption: String
        get() = "اختر خيارًا"
    override val next: String
        get() = "التالي"
    override val byClickingNextIAuthorize: String
        get() = "بالنقر على التالي، أُفوِّض شركة اوفر لوساطةالتأمين الإلكتروني بالوصول إلى بياناتي الشخصية وبيانات مركبتي للحصول على عروض التأمين."
    override val byClickingNext: String
        get() = "بالنقر على التالي، أُمنح شركة اوفر لوساطةالتأمين الإلكتروني الإذن باستخدام بياناتي للحصول على عروض من شركات التأمين ذات الصلة عند الحاجة. راجع سياسة الخصوصية الخاصة بنا."
    override val getQuotes: String
        get() = "احصل على العروض"
    override val youCanAddEditOrRemove: String
        get() = "يمكنك الإضافة أو التعديل أو الحذف"
    override val editList: String
        get() = "تعديل القائمة"
    override val effectiveDate: String
        get() = "تاريخ السريان"
    override val nationalIDSlashIqamaIDSlashCompanyUnifiedIDNEWOwner: String
        get() = "رقم الهوية الوطنية / رقم الإقامة / رقم الشركة الموحد (المالك الجديد)"
    override val unableToParseResponse: String
        get() = "تعذر تحليل الاستجابة"
    override val updateDriver: String
        get() = "تحديث السائق"
    override val mobileNumberShouldStartWith05Or5: String
        get() = "يجب أن يبدأ رقم الجوال بـ 05 أو 5"
    override val invalidMobileNumber: String
        get() = "رقم الجوال غير صحيح"
    override val mobileNumberIsRequired: String
        get() = "رقم الجوال مطلوب"
    override val nationalIdIsRequired: String
        get() = "الهوية الوطنية مطلوبة"
    override val successfullyUploaded: String
        get() = "تم الرفع بنجاح"
    override val byteArrayCannotBeNull: String
        get() = "لا يمكن أن يكون ByteArray فارغًا"
    override val vin: String
        get() = "رقم تعريف المركبة (VIN)"
    override val leftSide: String
        get() = "الجانب الأيسر"
    override val rightSide: String
        get() = "الجانب الأيمن"
    override val rear: String
        get() = "الخلف"
    override val front: String
        get() = "الأمام"
    override val gallery: String
        get() = "المعرض"
    override val camera: String
        get() = "الكاميرا"
    override val paymentInProgressCheckingPaymentStatus: String
        get() = "عملية الدفع جارية... ! يتم التحقق من حالة الدفع"
    override val letsGetStarted: String
        get() = "لنبدأ الآن"
    override val getStarted: String
        get() = "ابدأ الآن"
    override val discoverAmazingFeatures: String
        get() = "اكتشف الميزات الرائعة"
    override val discover: String
        get() = "اكتشف"
    override val compareTopOffersAndGetInsuredIn90JustSeconds: String
        get() = "قارن بين أفضل العروض واحصل على التأمين خلال 90 ثانية فقط"
    override val theMostTrustedInsurancePlatform: String
        get() = "أكثر منصات التأمين موثوقية"
    override val unknownErrorOccurred: String
        get() = "حدث خطأ غير معروف"
    override val passwordsDoNotMatch: String
        get() = "كلمات المرور غير متطابقة"
    override val invalidUserName: String
        get() = "اسم المستخدم غير صالح"
    override val knowMoreAboutTypes: String
        get() = "تعرف على المزيد حول الأنواع"
    override val getSpecializedCoverageForCustomOrImportedCars: String
        get() = "احصل على تغطية متخصصة للسيارات المخصصة أو المستوردة"
    override val easilyTransferInsuranceForYourNewlyPurchasedCar: String
        get() = "انقل التأمين بسهولة لمركبتك الجديدة"
    override val protectYourCarWithComprehensiveInsuranceCoverage: String
        get() = "حافظ على مركبتك بتأمين شامل"
    override val buyMotorInsurance: String
        get() = "اشترِ تأمين المركبات"
    override val invalidEmailFormat: String
        get() = "تنسيق البريد الإلكتروني غير صالح"
    override val activeQuotes: String
        get() = "العروض النشطة"
    override val policies: String
        get() = "السياسات"
    override val enterTheFourDigitOtp: String
        get() = "أدخل رمز التحقق المكون من 4 أرقام"
    override val enterTheFourDigitPaymentOtp: String
        get() = "أدخل رمز الدفع OTP المكون من 4 أرقام"
    override val noDataFound: String
        get() = "لم يتم العثور على بيانات"
    override val empty: String
        get() = "فارغ"
    override val ok: String
        get() = "موافق"
    override val inCaseOfAccidentAndClaimWakalaFixOfApprovedWarshas: String
        get() = "في حالة الحوادث والمطالبات، تتم الصيانة في ورش معتمدة من الوكالة"
    override val modificationReason: String
        get() = "سبب التعديل (اختياري)"
    override val anyModification: String
        get() = "أي تعديل"
    override val transmissionType: String
        get() = "نوع ناقل الحركة"
    override val accidentCount: String
        get() = "عدد الحوادث"
    override val vehicleParkedAtNight: String
        get() = "مكان وقوف السيارة ليلاً"
    override val expectedKMPerYear: String
        get() = "المسافة المتوقعة بالكيلومترات سنويًا"
    override val otherDetails: String
        get() = "تفاصيل أخرى"
    override val search: String
        get() = "بحث"
    override val buyPolicy: String
        get() = "شراء بوليصة"
    override val additionalCoverages: String
        get() = "التغطيات الإضافية"
    override val whatIsCoveredQuestionMark: String
        get() = "ما الذي يتم تغطيته؟"
    override val theAmountThatYouWillPayIfYouRaiseAClaimWithTheInsuranceCompany: String
        get() = "المبلغ الذي ستدفعه إذا قمت بتقديم مطالبة إلى شركة التأمين"
    override val deductible: String
        get() = "التحمل"
    override val drivingPercentage: String
        get() = "نسبة القيادة"
    override val deleteDriver: String
        get() = "حذف السائق"
    override val driversList: String
        get() = "قائمة السائقين"
    override val done: String
        get() = "تم"
    override val vehicleSpecification: String
        get() = "مواصفات السيارة (اختياري)"
    override val addDriver: String
        get() = "إضافة سائق"
    override val addLicence: String
        get() = "إضافة رخصة"
    override val licenceValidFor: String
        get() = "صلاحية الرخصة"
    override val drivingLicenceCountry: String
        get() = "بلد رخصة القيادة"
    override val licence: String
        get() = "الرخصة"
    override val driverNOCLastFiveYears: String
        get() = "عدم ممانعة للسائق في آخر خمس سنوات"
    override val driverNOALastFiveYears: String
        get() = "عدم وقوع حوادث للسائق في آخر خمس سنوات"
    override val driverBusinessCity: String
        get() = "مدينة عمل السائق"
    override val trafficViolation: String
        get() = "المخالفة المرورية"
    override val healthCondition: String
        get() = "الحالة الصحية"
    override val noOfChildrenBelow16: String
        get() = "عدد الأطفال تحت سن 16"
    override val education: String
        get() = "التعليم"
    override val driverRelationship: String
        get() = "علاقة السائق"
    override val vehicleNightParking: String
        get() = "مكان وقوف المركبة ليلاً"
    override val dobYear: String
        get() = "سنة الميلاد"
    override val dobMonth: String
        get() = "شهر الميلاد"
    override val addNewDriver: String
        get() = "إضافة سائق جديد"
    override val phoneNumberMustBeTenDigits: String
        get() = "يجب أن يكون رقم الهاتف مكونًا من 10 أرقام"
    override val oldPassword: String
        get() = "كلمة المرور القديمة"
    override val name: String
        get() = "الاسم"
    override val userProfile: String
        get() = "الملف الشخصي"
    override val yourTicketCreatedSuccessfully: String
        get() = "تم إنشاء تذكرتك بنجاح"
    override val failToCreateTicket: String
        get() = "فشل في إنشاء التذكرة"
    override val selectSequenceNo: String
        get() = "اختر رقم التسلسل"
    override val submit: String
        get() = "إرسال"
    override val yourQuery: String
        get() = "استفسارك"
    override val noPurchaseHistoryFound: String
        get() = "لم يتم العثور على سجل شراء"
    override val fieldIsRequired: String
        get() = "الحقل مطلوب"
    override val subject: String
        get() = "الموضوع"
    override val createdAt: String
        get() = "تم الإنشاء في"
    override val ticketNo: String
        get() = "رقم التذكرة"
    override val noTicketsCreatedYet: String
        get() = "لم يتم إنشاء أي تذاكر حتى الآن"
    override val firstName: String
        get() = "الاسم الأول"
    override val createTicket: String
        get() = "إنشاء تذكرة"
    override val save: String
        get() = "حفظ"
    override val thirtyDaysBefore: String
        get() = "قبل 30 يومًا"
    override val fifteenDaysBefore: String
        get() = "قبل 15 يومًا"
    override val sevenDaysBefore: String
        get() = "قبل 7 أيام"
    override val notifyMeAboutInsuranceExpiry: String
        get() = "أبلغني عند انتهاء التأمين"
    override val VALID: String
        get() = "صالح"
    override val EXPIRED: String
        get() = "منتهي"
    override val status: String
        get() = "الحالة"
    override val expireDate: String
        get() = "تاريخ الانتهاء"
    override val policyStatus: String
        get() = "حالة الوثيقة"
    override val SUCCESS: String
        get() = "نجاح"
    override val PENDING: String
        get() = "قيد الانتظار"
    override val amount: String
        get() = "المبلغ"
    override val referenceNo: String
        get() = "رقم المرجع"
    override val paymentStatus: String
        get() = "حالة الدفع"
    override val nationalID: String
        get() = "الهوية الوطنية"
    override val expiredIn: String
        get() = "انتهت في"
    override val quotesRefId: String
        get() = "معرّف المرجع للعروض"
    override val type: String
        get() = "النوع"
    override val driverId: String
        get() = "معرّف السائق"
    override val customNumber: String
        get() = "الرقم المخصص"
    override val plateNo: String
        get() = "رقم اللوحة"
    override val manufactureYear: String
        get() = "سنة التصنيع"
    override val make: String
        get() = "العلامة التجارية"
    override val mobile: String
        get() = "رقم الجوال"
    override val fullName: String
        get() = "الاسم الكامل"
    override val dateOfBirth: String
        get() = "تاريخ الميلاد"
    override val nationalId: String
        get() = "رقم الهوية الوطنية"
    override val expireOn: String
        get() = "ينتهي في"
    override val policyNumber: String
        get() = "رقم الوثيقة"
    override val expiredPolicies: String
        get() = "الوثائق المنتهية"
    override val activePolicies: String
        get() = "الوثائق النشطة"
    override val cancel: String
        get() = "إلغاء"
    override val areYouSureYouWantToLogout: String
        get() = "هل أنت متأكد أنك تريد تسجيل الخروج؟"
    override val logoutQuestionMark: String
        get() = "تسجيل الخروج؟"
    override val tickets: String
        get() = "التذاكر"
    override val purchasedPolicies: String
        get() = "الوثائق المشتراة"
    override val orders: String
        get() = "الطلبات"
    override val quotes: String
        get() = "العروض"
    override val policyHolder: String
        get() = "حامل الوثيقة"
    override val vehicle: String
        get() = "المركبة"
    override val driverProfiles: String
        get() = "ملفات السائقين"
    override val dashboard: String
        get() = "لوحة التحكم"
    override val insurance: String
        get() = "التأمين"
    override val profile: String
        get() = "الملف الشخصي"
    override val tryAgain: String
        get() = "حاول مرة أخرى"
    override val failToGetServices: String
        get() = "فشل في الحصول على الخدمات"
    override val startNow: String
        get() = "ابدأ الآن"
    override val loginOrSignUp: String
        get() = "تسجيل الدخول أو إنشاء حساب"
    override val logout: String
        get() = "تسجيل الخروج"
    override val changePhone: String
        get() = "تغيير الهاتف"
    override val changePassword: String
        get() = "تغيير كلمة المرور"
    override val downloadReceipt: String
        get() = "تحميل الإيصال"
    override val downloadIssuePolicy: String
        get() = "تحميل وثيقة المشكلة"
    override val download: String
        get() = "تحميل"
    override val timeRemaining: String
        get() = "الوقت المتبقي:"
    override val nationalIdWithStar: String
        get() = "رقم الهوية الوطنية *"
    override val enterOTP: String
        get() = "أدخل رمز التحقق"
    override val countryCode: String
        get() = "+966"
    override val mobileNoWithStar: String
        get() = "رقم الجوال *"
    override val signUpSuccessfully: String
        get() = "تم التسجيل بنجاح"
    override val selectSeqNo: String
        get() = "اختر رقم التسلسل"
    override val selectTicketType: String
        get() = "اختر نوع التذكرة"
    override val sequenceNo: String
        get() = "رقم التسلسل"
    override val selectYourInsurance: String
        get() = "اختر التأمين الخاص بك"
    override val payment: String
        get() = "الدفع"
    override val customCard: String
        get() = "بطاقة مخصصة"
    override val ownerTransfer: String
        get() = "تحويل الملكية"
    override val insureYourVehicle: String
        get() = "أمن مركبتك"
    override val unauthenticated: String
        get() = "غير مصرح"
    override val pleaseLoginToContinue: String
        get() = "يرجى تسجيل الدخول للمتابعة"
    override val updatePassword: String
        get() = "تغيير كلمة المرور"
    override val confirmPassword: String
        get() = "تأكيد كلمة المرور"
    override val newPassword: String
        get() = "كلمة المرور الجديدة"
    override val privacyPolicy: String
        get() = "سياسة الخصوصية"
    override val andText: String
        get() = " و "
    override val termsAndConditions: String
        get() = "الشروط والأحكام"
    override val mobileNumberNotAvailable: String
        get() = "رقم الجوال غير متوفر"
    override val noInfoFound: String
        get() = "لم يتم العثور على معلومات"
    override val verifyOtp: String
        get() = "تحقق من رمز التحقق"
    override val sendOtp: String
        get() = "إرسال رمز التحقق"
    override val emailNotAvailable: String
        get() = "البريد الإلكتروني غير متوفر"
    override val resendOTP: String
        get() = "إعادة إرسال رمز التحقق"
    override val otp: String
        get() = "رمز التحقق"
    override val iAgreeWith: String
        get() = "أوافق على "
    override val passwordValidationMessage: String
        get() = "يجب أن تحتوي كلمة المرور على 8 أحرف على الأقل"
    override val passwordIsRequired: String
        get() = "كلمة المرور مطلوبة"
    override val emailIsRequired: String
        get() = "البريد الإلكتروني مطلوب"
    override val alreadyHaveAccount: String
        get() = "لديك حساب بالفعل"
    override val register: String
        get() = "تسجيل"
    override val signUp: String
        get() = "إنشاء حساب"
    override val doNotHaveAccount: String
        get() = "ليس لديك حساب؟ "
    override val forgotPassword: String
        get() = "نسيت كلمة المرور"
    override val password: String
        get() = "كلمة المرور"
    override val email: String
        get() = "البريد الإلكتروني"
    override val emailStar: String
        get() = "البريد الإلكتروني *"
    override val signIn: String
        get() = "تسجيل الدخول"
    override val changeLanguage = "تغيير اللغة"
    override val notificationSettings = "إعدادات الإشعارات"
    override val settings = "الإعدادات"
    override val welcome = "مرحبًا"
    override val buttonLabel = "تغيير اللغة"
}
