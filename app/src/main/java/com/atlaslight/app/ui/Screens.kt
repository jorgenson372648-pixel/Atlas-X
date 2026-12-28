            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Atlas-X",
                    color = if (theme == AppTheme.Light) Color.Black else Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 28.sp,
                    letterSpacing = 3.sp
                )
            }