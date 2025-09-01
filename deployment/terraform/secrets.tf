locals {
  spring_data_mongodb_uri = "mongodb://${var.docdb_username}:${var.docdb_password}@${aws_docdb_cluster.this.endpoint}:27017/${var.mongo_db_name}?authSource=admin&ssl=true"
}

resource "aws_ssm_parameter" "spring_mongo_uri" {
  name        = "/${var.project_name}/SPRING_DATA_MONGODB_URI"
  description = "MongoDB URI for ${var.project_name} (SecureString)"
  type        = "SecureString"
  value       = local.spring_data_mongodb_uri

  tags = { Project = var.project_name }
}
