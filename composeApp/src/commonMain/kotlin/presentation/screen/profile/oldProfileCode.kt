package presentation.screen.profile


//val weight = 0.5f
//val modifier = Modifier.weight(weight)


/*CustomFlowLayout(
                                    maxItemsInEachRow = if (isMobile) 1 else 3,
                                ) {

                                    Column(modifier = modifier) {
                                        ItemColumn(

                                            title = LanguageManager.currentStrings.email,
                                            value = profileViewModel.profileData.data?.email.toString(),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        if (profileViewModel.profileData.data?.activeEmail == false) {
                                            Text(
                                                text = LanguageManager.currentStrings.verifyEmail,
                                                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                                                textAlign = TextAlign.End,
                                                color = AppColors.AppColor,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.End).clickable {
                                                    profileViewModel.profileData.data?.email?.let {

                                                        profileViewModel.sendEmailVerification(
                                                            onSuccess = {},
                                                            onError = {})

                                                    }
                                                })
                                        }
                                    }


                                    //Spacer(modifier = Modifier.height(spaceBwFields))
                                    ItemColumn(
                                        modifier = modifier,
                                        title = LanguageManager.currentStrings.mobile,
                                        value = "+966 " + userProfile?.mobileNumber.toString()
                                    )

                                    //Spacer(modifier = Modifier.height(spaceBwFields))
                                    ItemColumn(
                                        LanguageManager.currentStrings.nationalId,
                                        userProfile?.nationalId.toString(), modifier = modifier
                                    )

                                    //Spacer(modifier = Modifier.height(spaceBwFields))
                                    ItemColumn(
                                        LanguageManager.currentStrings.name,
                                        fullName.toString(),
                                        modifier = modifier
                                    )

                                    //Spacer(modifier = Modifier.height(spaceBwFields))
                                    ItemColumn(
                                        LanguageManager.currentStrings.status,
                                        "Active" *//*userProfile?.active.toString()*//*,
                                        modifier = modifier
                                    )
                                }

                                CustomFlowLayout {
                                    //Spacer(modifier = Modifier.height(spaceBwFields * 2))
                                    Button(
                                        modifier = Modifier.conditionalFillMaxWidth(isMobile)
                                            .background(
                                                AppColors.AppColor, RoundedCornerShape(10.dp)
                                            ), onClick = {
                                            profileViewModel.changeEmail = true
                                        }) {
                                        Text(
                                            color = AppColors.textColorOnAppColorBackground,
                                            text = LanguageManager.currentStrings.changeEmail
                                        )
                                    }

                                    //Spacer(modifier = Modifier.height(spaceBwFields * 2))
                                    Button(
                                        modifier = Modifier.conditionalFillMaxWidth(isMobile)
                                            .background(
                                                AppColors.AppColor, RoundedCornerShape(10.dp)
                                            ), onClick = {
                                            profileViewModel.isDialogVisible = true
                                        }) {
                                        Text(
                                            color = AppColors.textColorOnAppColorBackground,
                                            text = LanguageManager.currentStrings.changePassword
                                        )
                                    }

                                    //Spacer(modifier = Modifier.height(spaceBwFields))
                                    Button(
                                        modifier = Modifier.conditionalFillMaxWidth(isMobile)
                                            .background(
                                                AppColors.AppColor, RoundedCornerShape(10.dp)
                                            ),
                                        onClick = {
                                            profileViewModel.deActivateAccountDialog = true
                                        }
                                    ) {
                                        Text(
                                            color = AppColors.textColorOnAppColorBackground,
                                            text = LanguageManager.currentStrings.deleteAccount
                                        )
                                    }

                                    //Spacer(modifier = Modifier.height(spaceBwFields))
                                    Button(
                                        modifier = Modifier.conditionalFillMaxWidth(isMobile)
                                            .background(
                                                AppColors.AppColor, RoundedCornerShape(10.dp)
                                            ), onClick = {
                                            profileViewModel.isChangePhoneDialogVisible = true
                                        }) {
                                        Text(
                                            color = AppColors.textColorOnAppColorBackground,
                                            text = LanguageManager.currentStrings.changePhone
                                        )
                                    }

                                    //Spacer(modifier = Modifier.height(spaceBwFields))
                                    Button(
                                        modifier = Modifier.conditionalFillMaxWidth(isMobile)
                                            .background(
                                                AppColors.AppColor, RoundedCornerShape(10.dp)
                                            ),
                                        onClick = {
                                            profileViewModel.register2FAuthentication(
                                                onSuccess = {
                                                    profileViewModel.otpDialogVisible = true
                                                },
                                                onError = {}
                                            )
                                        }
                                    ) {
                                        Text(
                                            color = AppColors.textColorOnAppColorBackground,
                                            text = LanguageManager.currentStrings.twoFAuthentication
                                        )
                                    }


                                    //TwoFactorAuthenticationSection(profileViewModel)


                                }
*/